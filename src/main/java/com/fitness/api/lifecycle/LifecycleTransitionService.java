package com.fitness.api.lifecycle;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LifecycleTransitionService {

    private final Map<OrderStatus, List<OrderStatus>> orderTransitions;
    private final Map<MemberCardStatus, List<MemberCardStatus>> memberCardTransitions;

    public LifecycleTransitionService() {
        this.orderTransitions = buildOrderTransitions();
        this.memberCardTransitions = buildMemberCardTransitions();
    }

    public boolean canTransitionOrder(OrderStatus from, OrderStatus to) {
        return orderTransitions.get(from).contains(to);
    }

    public boolean canTransitionMemberCard(MemberCardStatus from, MemberCardStatus to) {
        return memberCardTransitions.get(from).contains(to);
    }

    private Map<OrderStatus, List<OrderStatus>> buildOrderTransitions() {
        Map<OrderStatus, List<OrderStatus>> transitions = new EnumMap<OrderStatus, List<OrderStatus>>(OrderStatus.class);
        transitions.put(OrderStatus.CREATED, Arrays.asList(OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED));
        transitions.put(OrderStatus.PENDING_PAYMENT, Arrays.asList(OrderStatus.PAID, OrderStatus.CANCELLED));
        transitions.put(OrderStatus.PAID, Arrays.asList(OrderStatus.FULFILLED, OrderStatus.REFUND_REQUESTED));
        transitions.put(OrderStatus.FULFILLED, Arrays.asList(OrderStatus.COMPLETED, OrderStatus.REFUND_REQUESTED));
        transitions.put(OrderStatus.COMPLETED, Collections.singletonList(OrderStatus.REFUND_REQUESTED));
        transitions.put(OrderStatus.REFUND_REQUESTED, Arrays.asList(OrderStatus.PARTIALLY_REFUNDED, OrderStatus.REFUNDED));
        transitions.put(OrderStatus.PARTIALLY_REFUNDED, Arrays.asList(OrderStatus.REFUND_REQUESTED, OrderStatus.REFUNDED));
        transitions.put(OrderStatus.REFUNDED, Collections.<OrderStatus>emptyList());
        transitions.put(OrderStatus.CANCELLED, Collections.<OrderStatus>emptyList());
        return transitions;
    }

    private Map<MemberCardStatus, List<MemberCardStatus>> buildMemberCardTransitions() {
        Map<MemberCardStatus, List<MemberCardStatus>> transitions =
                new EnumMap<MemberCardStatus, List<MemberCardStatus>>(MemberCardStatus.class);
        transitions.put(MemberCardStatus.PENDING_ACTIVATION,
                Arrays.asList(MemberCardStatus.ACTIVE, MemberCardStatus.CANCELLED, MemberCardStatus.REFUNDED));
        transitions.put(MemberCardStatus.ACTIVE,
                Arrays.asList(MemberCardStatus.FROZEN, MemberCardStatus.EXPIRED, MemberCardStatus.TRANSFERRED,
                        MemberCardStatus.REFUNDED, MemberCardStatus.CANCELLED));
        transitions.put(MemberCardStatus.FROZEN,
                Arrays.asList(MemberCardStatus.ACTIVE, MemberCardStatus.EXPIRED, MemberCardStatus.REFUNDED,
                        MemberCardStatus.CANCELLED));
        transitions.put(MemberCardStatus.EXPIRED, Collections.<MemberCardStatus>emptyList());
        transitions.put(MemberCardStatus.TRANSFERRED, Collections.<MemberCardStatus>emptyList());
        transitions.put(MemberCardStatus.REFUNDED, Collections.<MemberCardStatus>emptyList());
        transitions.put(MemberCardStatus.CANCELLED, Collections.<MemberCardStatus>emptyList());
        return transitions;
    }
}
