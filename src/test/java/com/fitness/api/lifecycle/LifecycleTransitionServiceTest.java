package com.fitness.api.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LifecycleTransitionServiceTest {

    private final LifecycleTransitionService service = new LifecycleTransitionService();

    @Test
    void allowsOrderToMoveFromPendingPaymentToPaid() {
        assertThat(service.canTransitionOrder(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID)).isTrue();
    }

    @Test
    void deniesRefundedOrderReturningToPaid() {
        assertThat(service.canTransitionOrder(OrderStatus.REFUNDED, OrderStatus.PAID)).isFalse();
    }

    @Test
    void allowsPendingCardToBecomeActive() {
        assertThat(service.canTransitionMemberCard(MemberCardStatus.PENDING_ACTIVATION, MemberCardStatus.ACTIVE)).isTrue();
    }

    @Test
    void allowsFrozenCardToBecomeActiveAgain() {
        assertThat(service.canTransitionMemberCard(MemberCardStatus.FROZEN, MemberCardStatus.ACTIVE)).isTrue();
    }

    @Test
    void deniesExpiredCardReturningToActive() {
        assertThat(service.canTransitionMemberCard(MemberCardStatus.EXPIRED, MemberCardStatus.ACTIVE)).isFalse();
    }
}
