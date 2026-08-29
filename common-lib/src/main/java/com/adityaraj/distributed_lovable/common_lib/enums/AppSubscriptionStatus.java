package com.adityaraj.distributed_lovable.common_lib.enums;

public enum AppSubscriptionStatus {

//    ACTIVE
//    AppSubscription is working normally
//    Customer has paid
//    User has full access to features
//    When: After successful payment, subscription is ongoing
    ACTIVE,


//    TRIALING
//    Customer is in a free trial period
//    No payment charged yet
//    User still has full access
//    When: You offer a 7-day/14-day/30-day free trial
//    What happens next: Trial ends → Stripe attempts first payment → becomes ACTIVE or PAST_DUE
    TRIALING,



//    CANCELED
//    AppSubscription has been terminated
//    No more billing
//    User should lose access
//    When:
//      Customer canceled manually
//      All payment retries failed
//      You cancelled it via API
//    Note: Can have a grace period (access until end of billing period)
    CANCELED,



//    PAST_DUE
//    Payment failed, but subscription not canceled yet
//    Stripe is retrying payment
//    When: Monthly renewal charge declined
//    Decision to make: Do you keep giving access during retries, or cut them off immediately?
//    What happens next:
//      Payment succeeds → becomes ACTIVE
//      All retries fail → becomes CANCELED
    PAST_DUE,


//    INCOMPLETE
//    AppSubscription created but first payment not completed
//    When:
//      Initial payment requires 3D Secure authentication (customer hasn't completed it)
//      Payment method needs additional action
//      First invoice hasn't been paid yet
//    What happens next:
//      Customer completes payment → becomes ACTIVE
//      Payment fails or times out → becomes INCOMPLETE_EXPIRED (not in your enum)
    INCOMPLETE
}
