package com.adityaraj.distributed_lovable.account_service.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String name;

    @Column(unique = true)
    String gatewayPriceId;

    Integer maxTokensPerDay;
    Integer maxPreviews;
    Integer maxProjects;
    Boolean unlimitedAi;
    Boolean active;

}