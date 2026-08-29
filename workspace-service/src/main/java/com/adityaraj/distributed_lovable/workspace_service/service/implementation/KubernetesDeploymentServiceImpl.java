package com.adityaraj.distributed_lovable.workspace_service.service.implementation;

import com.adityaraj.distributed_lovable.workspace_service.dto.deploy.DeployResponse;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.DeploymentService;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.ExecWatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class KubernetesDeploymentServiceImpl implements DeploymentService {

    private final KubernetesClient client;
    private final StringRedisTemplate redisTemplate;
    private final ReentrantLock claimLock = new ReentrantLock();

    @Value("${app.preview.namespace}")
    private String namespace;
    @Value("${app.preview.domain}")
    private String baseDomain;
    @Value("${app.preview.proxy-port}")
    private String proxyPort;

    private static final String POOL_LABEL = "status";
    private static final String PROJECT_LABEL = "project-id";
    private static final String IDLE = "idle";
    private static final String BUSY = "busy";

    private static final String STATUS_PREFIX = "deploy-status:";
    private static final String ROUTE_PREFIX = "route:";

    private static final String STATUS_DEPLOYING = "DEPLOYING";
    private static final String STATUS_READY = "READY";
    private static final String STATUS_FAILED = "FAILED";

    private static final Pattern EXIT_CODE_PATTERN = Pattern.compile("__EXIT_CODE__:(\\d+)\\s*$");

    private static final int WAIT_FOR_IDLE_POD_SECONDS = 60;
    private static final int SYNC_TIMEOUT_SECONDS = 180;
    private static final int INSTALL_TIMEOUT_SECONDS = 1800;
    private static final int VITE_WAIT_TIMEOUT_SECONDS = 240;
    private static final int SHORT_EXEC_TIMEOUT_SECONDS = 20;

    @Override
    public DeployResponse deploy(Long projectId) {
        String domain = "preview-" + projectId + "." + baseDomain;
        String formattedUrl = proxyPort.equals("80")
                ? "https://" + domain
                : "https://" + domain + ":" + proxyPort;

        Pod existingPod = findActivePod(projectId);
        if (existingPod != null) {
            String podName = existingPod.getMetadata().getName();
            if (isViteServing(podName)) {
                log.info("Found active serving pod {} for project {}. Reusing it.", podName, projectId);
                registerRoute(domain, existingPod);
                setStatus(domain, STATUS_READY);
                return new DeployResponse(formattedUrl);
            }

            log.warn("Found stale busy pod {} for project {}. Releasing it and redeploying.", podName, projectId);
            releasePod(podName);
        }

        setStatus(domain, STATUS_DEPLOYING);

        CompletableFuture.runAsync(() -> {
            try {
                claimAndStartNewPod(projectId, domain, formattedUrl);
                setStatus(domain, STATUS_READY);
            } catch (Exception e) {
                log.error("Deployment failed for project {}. {}", projectId, e.getMessage(), e);
                setStatus(domain, STATUS_FAILED);
                redisTemplate.delete(ROUTE_PREFIX + domain);
            }
        });

        return new DeployResponse(formattedUrl);
    }

    @Override
    public String getDeployStatus(Long projectId) {
        String domain = "preview-" + projectId + "." + baseDomain;
        String status = redisTemplate.opsForValue().get(STATUS_PREFIX + domain);
        return status != null ? status : "UNKNOWN";
    }

    private Pod findActivePod(Long projectId) {
        return client.pods().inNamespace(namespace)
                .withLabel(PROJECT_LABEL, projectId.toString())
                .withLabel(POOL_LABEL, BUSY)
                .list()
                .getItems()
                .stream()
                .filter(pod -> pod.getStatus() != null && "Running".equals(pod.getStatus().getPhase()))
                .findFirst()
                .orElse(null);
    }

    private void claimAndStartNewPod(Long projectId, String domain, String formattedUrl) {
        Pod pod = claimIdlePod(projectId);
        String podName = pod.getMetadata().getName();

        log.info("Claiming pod {} for project {}", podName, projectId);

        try {
            syncProjectFiles(podName, projectId);
            installDependencies(podName);
            verifyDependencies(podName);
            startViteServer(podName);
            waitForVitePort(podName);

            // Best effort. If watcher start fails, the preview should still remain usable.
            startSyncWatcher(podName, projectId);

            Pod updatedPod = client.pods().inNamespace(namespace).withName(podName).get();
            registerRoute(domain, updatedPod);

            log.info("Deployment successful: {}", formattedUrl);
        } catch (Exception e) {
            log.error("Deployment failed for project {} on pod {}.", projectId, podName, e);
            cleanupAndReleasePod(podName);
            throw new RuntimeException("Failed to deploy project " + projectId + ": " + e.getMessage(), e);
        }
    }

    private Pod claimIdlePod(Long projectId) {
        claimLock.lock();
        try {
            long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(WAIT_FOR_IDLE_POD_SECONDS);

            while (true) {
                Pod pod = client.pods().inNamespace(namespace)
                        .withLabel(POOL_LABEL, IDLE)
                        .list()
                        .getItems()
                        .stream()
                        .filter(p -> p.getStatus() != null && "Running".equals(p.getStatus().getPhase()))
                        .findFirst()
                        .orElse(null);

                if (pod != null) {
                    String podName = pod.getMetadata().getName();

                    client.pods().inNamespace(namespace).withName(podName).edit(p -> {
                        if (p.getMetadata().getLabels() == null) {
                            p.getMetadata().setLabels(new HashMap<>());
                        }
                        p.getMetadata().getLabels().put(POOL_LABEL, BUSY);
                        p.getMetadata().getLabels().put(PROJECT_LABEL, projectId.toString());
                        return p;
                    });

                    Pod claimed = client.pods().inNamespace(namespace).withName(podName).get();
                    if (claimed != null) {
                        return claimed;
                    }

                    throw new RuntimeException("Pod was claimed but could not be re-fetched: " + podName);
                }

                if (System.currentTimeMillis() > deadline) {
                    throw new RuntimeException("No idle runners available. Please scale up the runner-pool.");
                }

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while waiting for idle runner pod", ie);
                }
            }
        } finally {
            claimLock.unlock();
        }
    }

    private void syncProjectFiles(String podName, Long projectId) {
        String syncScript = String.format(
                "set -e; " +
                        "rm -rf /app/* /app/.[!.]* /app/..?* 2>/dev/null || true; " +
                        "mc mirror --overwrite --exclude node_modules --exclude .vite --exclude dist myminio/projects/%d/ /app/ || true; " +
                        "test -f /app/package.json; " +
                        "test -f /app/vite.config.js; " +
                        "test -f /app/src/main.tsx; " +
                        "echo SYNC_COMPLETED",
                projectId
        );

        String output = execShellCommand(podName, "syncer", SYNC_TIMEOUT_SECONDS, syncScript);
        if (!output.contains("SYNC_COMPLETED")) {
            throw new RuntimeException("Project sync did not complete correctly");
        }
    }

    private void installDependencies(String podName) {
        String installScript =
                "cd /app && " +
                        "npm install --include=dev --no-audit --no-fund --legacy-peer-deps " +
                        "--fetch-retries=3 --fetch-retry-mintimeout=2000 --fetch-retry-maxtimeout=10000 " +
                        "> /app/npm-install.log 2>&1";

        execShellCommand(podName, "runner", INSTALL_TIMEOUT_SECONDS, installScript);
    }

    private void verifyDependencies(String podName) {
        String verifyScript =
                "test -d /app/node_modules; " +
                        "test -x /app/node_modules/.bin/vite; " +
                        "echo DEPS_OK";

        String output = execShellCommand(podName, "runner", SHORT_EXEC_TIMEOUT_SECONDS, verifyScript);
        if (!output.contains("DEPS_OK")) {
            throw new RuntimeException("Dependencies verification failed");
        }
    }

    private void startViteServer(String podName) {
        String startScript =
                "cd /app && " +
                        "nohup npm run dev -- --host 0.0.0.0 --port 5173 > /app/dev.log 2>&1 < /dev/null &";

        execShellCommand(podName, "runner", SHORT_EXEC_TIMEOUT_SECONDS, startScript);
    }

    private void startSyncWatcher(String podName, Long projectId) {
        String watchScript = String.format(
                "nohup sh -c 'while true; do " +
                        "mc mirror --overwrite --exclude node_modules --exclude .vite --exclude dist myminio/projects/%d/ /app/ >> /app/sync.log 2>&1; " +
                        "sleep 3; " +
                        "done' > /dev/null 2>&1 < /dev/null &",
                projectId
        );

        try {
            execShellCommand(podName, "syncer", SHORT_EXEC_TIMEOUT_SECONDS, watchScript);
        } catch (Exception e) {
            log.warn("Sync watcher could not be started for pod {}. Preview will still stay up: {}", podName, e.getMessage());
        }
    }

    private void waitForVitePort(String podName) {
        String waitScript =
                "i=0; " +
                        "until node -e \"const net=require('net');" +
                        "const s=net.createConnection({host:'127.0.0.1',port:5173});" +
                        "s.on('connect',()=>{s.end();process.exit(0)});" +
                        "s.on('error',()=>process.exit(1));" +
                        "setTimeout(()=>process.exit(1),1000);\"; do " +
                        "sleep 1; i=$((i+1)); " +
                        "if [ $i -ge " + VITE_WAIT_TIMEOUT_SECONDS + " ]; then " +
                        "echo 'Vite failed to start'; " +
                        "cat /app/dev.log || true; " +
                        "cat /app/npm-install.log || true; " +
                        "exit 1; " +
                        "fi; " +
                        "done";

        execShellCommand(podName, "runner", VITE_WAIT_TIMEOUT_SECONDS + 60, waitScript);
    }

    private boolean isViteServing(String podName) {
        String checkScript =
                "node -e \"const net=require('net');" +
                        "const s=net.createConnection({host:'127.0.0.1',port:5173});" +
                        "s.on('connect',()=>{s.end();process.exit(0)});" +
                        "s.on('error',()=>process.exit(1));" +
                        "setTimeout(()=>process.exit(1),1000);\"";

        try {
            execShellCommand(podName, "runner", 15, checkScript);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void registerRoute(String domain, Pod pod) {
        String podIp = pod.getStatus().getPodIP();
        if (podIp == null) {
            throw new RuntimeException("Pod is running but has no IP!");
        }

        redisTemplate.opsForValue().set(ROUTE_PREFIX + domain, podIp + ":5173", 6, TimeUnit.HOURS);
        log.info("Route Registered: {} -> {}", domain, podIp);
    }

    private void setStatus(String domain, String status) {
        int ttlMinutes = STATUS_READY.equals(status) ? 360 : 30;
        redisTemplate.opsForValue().set(STATUS_PREFIX + domain, status, ttlMinutes, TimeUnit.MINUTES);
    }

    private void cleanupAndReleasePod(String podName) {
        try {
            execBestEffortShellCommand(podName, "runner",
                    "if command -v pkill >/dev/null 2>&1; then " +
                            "pkill -f 'npm run dev' || true; " +
                            "pkill -f '/app/node_modules/.bin/vite' || true; " +
                            "pkill -f 'vite --host 0.0.0.0 --port 5173' || true; " +
                            "fi; true");
        } catch (Exception e) {
            log.warn("Runner cleanup failed for pod {}: {}", podName, e.getMessage());
        }

        try {
            execBestEffortShellCommand(podName, "syncer",
                    "if command -v pkill >/dev/null 2>&1; then " +
                            "pkill -f 'mc mirror' || true; " +
                            "fi; true");
        } catch (Exception e) {
            log.warn("Syncer cleanup failed for pod {}: {}", podName, e.getMessage());
        }

        releasePod(podName);
    }

    private void releasePod(String podName) {
        try {
            client.pods().inNamespace(namespace).withName(podName).edit(p -> {
                if (p.getMetadata().getLabels() == null) {
                    p.getMetadata().setLabels(new HashMap<>());
                }
                p.getMetadata().getLabels().put(POOL_LABEL, IDLE);
                p.getMetadata().getLabels().remove(PROJECT_LABEL);
                return p;
            });
        } catch (Exception e) {
            log.warn("Failed to release pod {} back to idle: {}", podName, e.getMessage());
        }
    }

    private String execShellCommand(String podName, String container, int timeoutSeconds, String script) {
        String wrappedScript = "(" + script + "); code=$?; printf '\\n__EXIT_CODE__:%s\\n' \"$code\"; exit 0";

        log.debug("Exec in {}:{} -> {}", podName, container, script);

        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        CompletableFuture<Void> closed = new CompletableFuture<>();

        try (ExecWatch ignored = client.pods()
                .inNamespace(namespace)
                .withName(podName)
                .inContainer(container)
                .writingOutput(stdout)
                .writingError(stderr)
                .usingListener((code, reason) -> closed.complete(null))
                .exec("sh", "-lc", wrappedScript)) {

            closed.get(timeoutSeconds, TimeUnit.SECONDS);

            String out = stdout.toString(StandardCharsets.UTF_8);
            String err = stderr.toString(StandardCharsets.UTF_8);

            if (!err.isBlank()) {
                log.debug("Exec stderr [{}:{}]: {}", podName, container, err);
            }

            int exitCode = extractExitCode(out);
            String cleanOut = stripExitMarker(out);

            if (!cleanOut.isBlank()) {
                log.debug("Exec stdout [{}:{}]: {}", podName, container, cleanOut);
            }

            if (exitCode != 0) {
                throw new RuntimeException(
                        "Command failed in pod " + podName + " container " + container +
                                " with exit code " + exitCode +
                                "\nSTDOUT:\n" + cleanOut +
                                "\nSTDERR:\n" + err
                );
            }

            return cleanOut;
        } catch (Exception e) {
            log.error("Exec failed in pod {} container {}", podName, container, e);
            throw new RuntimeException("Pod Execution Failed in " + podName + "/" + container + ": " + e.getMessage(), e);
        }
    }

    private void execBestEffortShellCommand(String podName, String container, String script) {
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();

        try (ExecWatch ignored = client.pods()
                .inNamespace(namespace)
                .withName(podName)
                .inContainer(container)
                .writingOutput(stdout)
                .writingError(stderr)
                .exec("sh", "-lc", script)) {

            Thread.sleep(700);
        } catch (Exception e) {
            String out = stdout.toString(StandardCharsets.UTF_8);
            String err = stderr.toString(StandardCharsets.UTF_8);
            log.warn("Best-effort exec failed in pod {} container {}. stdout={}, stderr={}, err={}",
                    podName, container, out, err, e.getMessage());
        }
    }

    private int extractExitCode(String output) {
        Matcher matcher = EXIT_CODE_PATTERN.matcher(output);
        if (!matcher.find()) {
            throw new RuntimeException("Missing exit code marker from exec output");
        }
        return Integer.parseInt(matcher.group(1));
    }

    private String stripExitMarker(String output) {
        return output.replaceFirst("(?s)\\n?__EXIT_CODE__:\\d+\\s*$", "").trim();
    }
}