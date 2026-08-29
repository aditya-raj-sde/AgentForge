package com.adityaraj.distributed_lovable.account_service.service.implementation;


import com.adityaraj.distributed_lovable.account_service.dto.subscription.CheckoutRequest;
import com.adityaraj.distributed_lovable.account_service.dto.subscription.CheckoutResponse;
import com.adityaraj.distributed_lovable.account_service.dto.subscription.PortalResponse;
import com.adityaraj.distributed_lovable.account_service.entity.AppPlan;
import com.adityaraj.distributed_lovable.account_service.entity.AppUser;
import com.adityaraj.distributed_lovable.account_service.repository.AppPlanRepository;
import com.adityaraj.distributed_lovable.account_service.repository.AppUserRepository;
import com.adityaraj.distributed_lovable.account_service.service.contract.AppSubscriptionService;
import com.adityaraj.distributed_lovable.account_service.service.contract.PaymentProcessor;
import com.adityaraj.distributed_lovable.common_lib.enums.AppSubscriptionStatus;
import com.adityaraj.distributed_lovable.common_lib.error.AppBadRequestException;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class StripePaymentProcessorImpl implements PaymentProcessor {
    // =====================================================================================================================
    AppPlanRepository appPlanRepository;
    AppUserRepository appUserRepository;
    AppSubscriptionService appSubscriptionService;
    AuthUtil authUtil;
    @Value("${app.frontend.url}")
    @NonFinal
    String frontendUrl;
    // =====================================================================================================================

    @Override
    public CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request) {
        AppPlan appPlan = appPlanRepository.findById(request.planId())
                .orElseThrow(() -> new AppResourceNotFoundException("AppPlan", request.planId()));
        Long userId = authUtil.getCurrentUserId();
        AppUser appUser = appUserRepository.findById(userId)
                .orElseThrow(() -> new AppResourceNotFoundException("AppUser", userId));
        var params = SessionCreateParams.builder()
                .addLineItem(
                        SessionCreateParams.LineItem
                                .builder()
                                .setPrice(appPlan.getGatewayPriceId())
                                .setQuantity(1L)
                                .build()
                )
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSubscriptionData(
                        new SessionCreateParams.SubscriptionData
                                .Builder()
                                .setBillingMode(SessionCreateParams
                                        .SubscriptionData.BillingMode
                                        .builder()
                                        .setType(SessionCreateParams
                                                .SubscriptionData
                                                .BillingMode
                                                .Type.FLEXIBLE)
                                        .build())
                                .build()
                )
                .setSuccessUrl(frontendUrl + "/success.html?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendUrl + "/cancel.html")
                .putMetadata("userId", userId.toString())
                .putMetadata("planId", appPlan.getId().toString());
        try {
            String stripeCustomerId = appUser.getStripeCustomerId();
            if (stripeCustomerId == null || stripeCustomerId.isEmpty())
                params.setCustomerEmail(appUser.getUsername());
            else
                params.setCustomer(stripeCustomerId);
            Session session = Session.create(params.build());
            return new CheckoutResponse(session.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public PortalResponse openCustomerPortal() {
        Long userId = authUtil.getCurrentUserId();
        AppUser user = getAppUser(userId);
        String stripeCustomerId = user.getStripeCustomerId();

        if (stripeCustomerId == null || stripeCustomerId.isEmpty()) {
            throw new AppBadRequestException("AppUser does not have a Stripe Customer Id, AppUserId:" + userId);
        }

        try {
            var portalSession = com.stripe.model.billingportal.Session.create(
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(stripeCustomerId)
                            .setReturnUrl(frontendUrl)
                            .build()
            );

            return new PortalResponse(portalSession.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata) {
        log.debug("Handling stripe event: {}", type);
        switch (type) {
            case "checkout.session.completed" ->
                    handleCheckoutSessionCompleted((Session) stripeObject, metadata); // one-time, on checkout completed
            case "customer.subscription.updated" ->
                    handleCustomerSubscriptionUpdated((Subscription) stripeObject); // when user cancels, upgrades or any updates
            case "customer.subscription.deleted" ->
                    handleCustomerSubscriptionDeleted((Subscription) stripeObject); // when subscription ends, revoke the access
            case "invoice.paid" ->
                    handleInvoicePaid((Invoice) stripeObject); // when invoice is paid
            case "invoice.payment_failed" ->
                    handleInvoicePaymentFailed((Invoice) stripeObject); // when invoice is not paid, mark as PAST_DUE
            default -> handleUnknownEventType(type);
        }
    }
    /*-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    -x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-*/
    //Internal methods:
    private void handleCheckoutSessionCompleted(Session session, Map<String, String> metadata) {
        if (session == null) {
            log.error("session object was null");
            return;
        }
        Long userId = Long.parseLong(metadata.get("userId"));
        Long planId = Long.parseLong(metadata.get("planId"));
        String stripeSubscriptionId = session.getSubscription();
        String stripeCustomerId = session.getCustomer();
        AppUser appUser = getAppUser(userId);
        if (appUser.getStripeCustomerId() == null) {
            appUser.setStripeCustomerId(stripeCustomerId);
            appUserRepository.save(appUser);
        }
        appSubscriptionService.activateSubscription(userId, planId, stripeSubscriptionId, stripeCustomerId);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private void handleCustomerSubscriptionUpdated(Subscription subscription) {
        if (subscription == null) {
            log.error("subscription object was null inside handleCustomerSubscriptionUpdated");
            return;
        }
        AppSubscriptionStatus status = mapStripeStatusToEnum(subscription.getStatus());
        if (status == null) {
            log.warn("Unknown status '{}' for subscription {}", subscription.getStatus(), subscription.getId());
            return;
        }
        SubscriptionItem item = subscription.getItems().getData().getFirst();
        Instant periodStart = toInstant(item.getCurrentPeriodStart());
        Instant periodEnd = toInstant(item.getCurrentPeriodEnd());
        Long planId = resolvePlanId(item.getPrice());
        appSubscriptionService.updateSubscription(
                subscription.getId(), status, periodStart, periodEnd,
                subscription.getCancelAtPeriodEnd(), planId
        );

    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private void handleCustomerSubscriptionDeleted(Subscription subscription) {
        if (subscription == null) {
            log.error("subscription object was null inside handleCustomerSubscriptionDeleted");
            return;
        }
        appSubscriptionService.cancelSubscription(subscription.getId());
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private void handleInvoicePaid(Invoice invoice) {
        String subId = extractSubscriptionId(invoice);
        if (subId == null) return;

        try {
            Subscription subscription = Subscription.retrieve(subId); //sdk calling the Stripe server
            var item = subscription.getItems().getData().getFirst();

            Instant periodStart = toInstant(item.getCurrentPeriodStart());
            Instant periodEnd = toInstant(item.getCurrentPeriodEnd());

            appSubscriptionService.renewSubscriptionPeriod(
                    subId,
                    periodStart,
                    periodEnd
            );

        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private void handleInvoicePaymentFailed(Invoice invoice) {
        String subId = extractSubscriptionId(invoice);
        if (subId == null) return;

        appSubscriptionService.markSubscriptionPastDue(subId);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private static void handleUnknownEventType(String type) {
        log.debug("Ignoring the event: {}", type);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private AppUser getAppUser(Long userId) {
        return appUserRepository.findById(userId).orElseThrow(() ->
                new AppResourceNotFoundException("user", userId));
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private AppSubscriptionStatus mapStripeStatusToEnum(String status) {
        return switch (status) {
            case "active" -> AppSubscriptionStatus.ACTIVE;
            case "trialing" -> AppSubscriptionStatus.TRIALING;
            case "past_due", "unpaid", "paused", "incomplete_expired" -> AppSubscriptionStatus.PAST_DUE;
            case "canceled" -> AppSubscriptionStatus.CANCELED;
            case "incomplete" -> AppSubscriptionStatus.INCOMPLETE;
            default -> {
                log.warn("Unmapped Stripe status: {}", status);
                yield null;
            }
        };
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private Instant toInstant(Long epoch) {
        return epoch != null ? Instant.ofEpochSecond(epoch) : null;
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private Long resolvePlanId(Price price) {
        if (price == null || price.getId() == null) return null;
        return appPlanRepository.findByGatewayPriceId(price.getId())
                .map(AppPlan::getId)
                .orElse(null);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private String extractSubscriptionId(Invoice invoice) {
        var parent = invoice.getParent();
        if (parent == null) return null;
        var subDetails = parent.getSubscriptionDetails();
        if (subDetails == null) return null;
        return subDetails.getSubscription();
    }

    // =====================================================================================================================

}