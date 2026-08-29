package com.adityaraj.distributed_lovable.account_service.entity;

import com.adityaraj.distributed_lovable.common_lib.enums.AppSubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "app_user_id")
    AppUser appUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "app_plan_id")
    AppPlan appPlan;

    @Enumerated(value = EnumType.STRING)
    AppSubscriptionStatus status;

    String gatewaySubscriptionId;

    Instant currentPeriodStart;
    Instant currentPeriodEnd;
    @Builder.Default
    Boolean cancelAtPeriodEnd = false;

    @CreationTimestamp
    Instant createdAt;
    @UpdateTimestamp
    Instant updatedAt;

}