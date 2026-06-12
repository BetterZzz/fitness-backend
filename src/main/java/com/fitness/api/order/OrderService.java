package com.fitness.api.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.api.lifecycle.LifecycleTransitionService;
import com.fitness.api.lifecycle.OrderStatus;
import com.fitness.api.member.Member;
import com.fitness.api.member.mapper.MemberMapper;
import com.fitness.api.order.mapper.OrderItemMapper;
import com.fitness.api.order.mapper.OrderMapper;
import com.fitness.api.product.CardProduct;
import com.fitness.api.product.CardProductStore;
import com.fitness.api.product.mapper.CardProductMapper;
import com.fitness.api.product.mapper.CardProductStoreMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final MemberMapper memberMapper;
    private final StoreMapper storeMapper;
    private final CardProductMapper cardProductMapper;
    private final CardProductStoreMapper cardProductStoreMapper;
    private final LifecycleTransitionService lifecycleTransitionService;

    public OrderService(OrderMapper orderMapper,
                        OrderItemMapper orderItemMapper,
                        MemberMapper memberMapper,
                        StoreMapper storeMapper,
                        CardProductMapper cardProductMapper,
                        CardProductStoreMapper cardProductStoreMapper,
                        LifecycleTransitionService lifecycleTransitionService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.memberMapper = memberMapper;
        this.storeMapper = storeMapper;
        this.cardProductMapper = cardProductMapper;
        this.cardProductStoreMapper = cardProductStoreMapper;
        this.lifecycleTransitionService = lifecycleTransitionService;
    }

    public List<OrderResponse> list(String keyword, Long storeId, String status, String paymentStatus) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getUpdatedAt);
        if (storeId != null) {
            queryWrapper.eq(Order::getStoreId, storeId);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(Order::getStatus, status);
        }
        if (StringUtils.hasText(paymentStatus)) {
            queryWrapper.eq(Order::getPaymentStatus, paymentStatus);
        }
        List<Order> orders = orderMapper.selectList(queryWrapper);
        List<OrderResponse> responses = buildResponses(orders);
        if (!StringUtils.hasText(keyword)) {
            return responses;
        }
        String normalized = keyword.trim();
        List<OrderResponse> filtered = new ArrayList<OrderResponse>();
        for (OrderResponse response : responses) {
            if (contains(response.getOrderNo(), normalized)
                    || contains(response.getMemberName(), normalized)
                    || contains(response.getMemberPhone(), normalized)) {
                filtered.add(response);
            }
        }
        return filtered;
    }

    public OrderResponse create(OrderCreateRequest request) {
        requireMember(request.getMemberId());
        requireStore(request.getStoreId());
        List<ProductSnapshot> productSnapshots = prepareProductSnapshots(request);
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setOrderNo(generateOrderNo(now));
        order.setMemberId(request.getMemberId());
        order.setStoreId(request.getStoreId());
        order.setBusinessType(request.getBusinessType());
        order.setTotalAmount(sumTotalAmount(productSnapshots));
        order.setPaymentChannel(request.getPaymentChannel());
        order.setPaymentStatus("unpaid");
        order.setRefundStatus("none");
        order.setStatus("pending_payment");
        order.setInvoiceRequired(request.getInvoiceRequired());
        order.setRemark(request.getRemark());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderMapper.insert(order);

        for (ProductSnapshot snapshot : productSnapshots) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(snapshot.product.getId());
            item.setProductName(snapshot.product.getName());
            item.setQuantity(snapshot.quantity);
            item.setUnitPrice(snapshot.product.getPrice());
            item.setLineAmount(snapshot.lineAmount);
            orderItemMapper.insert(item);
        }
        return getDetail(order.getId());
    }

    public OrderResponse getDetail(Long id) {
        Order order = requireOrder(id);
        return buildResponses(Collections.singletonList(order)).get(0);
    }

    public OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request) {
        Order order = requireOrder(id);
        OrderStatus currentStatus = parseOrderStatus(order.getStatus());
        OrderStatus nextStatus = parseOrderStatus(request.getStatus());
        if (!lifecycleTransitionService.canTransitionOrder(currentStatus, nextStatus)) {
            throw new IllegalArgumentException("订单状态流转不合法");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(request.getStatus());
        applyDerivedStatus(order, request.getStatus(), now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        return getDetail(id);
    }

    private List<ProductSnapshot> prepareProductSnapshots(OrderCreateRequest request) {
        Set<Long> productIds = new LinkedHashSet<Long>();
        for (OrderItemCreateRequest item : request.getItems()) {
            productIds.add(item.getProductId());
        }
        Map<Long, CardProduct> productMap = new HashMap<Long, CardProduct>();
        for (Long productId : productIds) {
            CardProduct product = cardProductMapper.selectById(productId);
            if (product == null) {
                throw new IllegalArgumentException("存在无效卡项");
            }
            productMap.put(product.getId(), product);
        }
        Set<Long> scopedProductIds = loadScopedProductIds(request.getStoreId(), productIds);

        List<ProductSnapshot> snapshots = new ArrayList<ProductSnapshot>();
        for (OrderItemCreateRequest itemRequest : request.getItems()) {
            CardProduct product = productMap.get(itemRequest.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("存在无效卡项");
            }
            if (!"active".equals(product.getStatus())) {
                throw new IllegalArgumentException("卡项已下架");
            }
            if (!request.getBusinessType().equals(product.getType())) {
                throw new IllegalArgumentException("订单业务类型与卡项类型不一致");
            }
            if (!scopedProductIds.contains(product.getId())) {
                throw new IllegalArgumentException("卡项不适用于当前门店");
            }
            BigDecimal lineAmount = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity().longValue()));
            snapshots.add(new ProductSnapshot(product, itemRequest.getQuantity(), lineAmount));
        }
        return snapshots;
    }

    private Set<Long> loadScopedProductIds(Long storeId, Set<Long> productIds) {
        List<CardProductStore> relations = cardProductStoreMapper.selectList(
                new LambdaQueryWrapper<CardProductStore>()
                        .eq(CardProductStore::getStoreId, storeId)
                        .in(CardProductStore::getProductId, productIds)
        );
        Set<Long> scopedProductIds = new LinkedHashSet<Long>();
        for (CardProductStore relation : relations) {
            scopedProductIds.add(relation.getProductId());
        }
        return scopedProductIds;
    }

    private BigDecimal sumTotalAmount(List<ProductSnapshot> productSnapshots) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ProductSnapshot snapshot : productSnapshots) {
            totalAmount = totalAmount.add(snapshot.lineAmount);
        }
        return totalAmount;
    }

    private List<OrderResponse> buildResponses(List<Order> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> memberIds = new LinkedHashSet<Long>();
        Set<Long> storeIds = new LinkedHashSet<Long>();
        Set<Long> orderIds = new LinkedHashSet<Long>();
        for (Order order : orders) {
            memberIds.add(order.getMemberId());
            storeIds.add(order.getStoreId());
            orderIds.add(order.getId());
        }

        Map<Long, Member> memberMap = new HashMap<Long, Member>();
        for (Member member : memberMapper.selectBatchIds(memberIds)) {
            memberMap.put(member.getId(), member);
        }

        Map<Long, Store> storeMap = new HashMap<Long, Store>();
        for (Store store : storeMapper.selectBatchIds(storeIds)) {
            storeMap.put(store.getId(), store);
        }

        List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds)
                        .orderByAsc(OrderItem::getId)
        );
        Map<Long, List<OrderItemResponse>> itemMap = new LinkedHashMap<Long, List<OrderItemResponse>>();
        for (Order order : orders) {
            itemMap.put(order.getId(), new ArrayList<OrderItemResponse>());
        }
        for (OrderItem orderItem : orderItems) {
            List<OrderItemResponse> items = itemMap.get(orderItem.getOrderId());
            if (items != null) {
                items.add(new OrderItemResponse(orderItem));
            }
        }

        List<OrderResponse> responses = new ArrayList<OrderResponse>();
        for (Order order : orders) {
            Member member = memberMap.get(order.getMemberId());
            Store store = storeMap.get(order.getStoreId());
            responses.add(new OrderResponse(
                    order,
                    member == null ? null : member.getName(),
                    member == null ? null : member.getPhone(),
                    store == null ? null : store.getName(),
                    itemMap.get(order.getId())
            ));
        }
        return responses;
    }

    private void applyDerivedStatus(Order order, String nextStatus, LocalDateTime now) {
        if ("paid".equals(nextStatus) || "fulfilled".equals(nextStatus) || "completed".equals(nextStatus)) {
            order.setPaymentStatus("paid");
            if (order.getPaidAt() == null) {
                order.setPaidAt(now);
            }
            return;
        }
        if ("refund_requested".equals(nextStatus)) {
            order.setPaymentStatus("paid");
            if (order.getPaidAt() == null) {
                order.setPaidAt(now);
            }
            order.setRefundStatus("requested");
            return;
        }
        if ("partially_refunded".equals(nextStatus)) {
            order.setPaymentStatus("partially_refunded");
            if (order.getPaidAt() == null) {
                order.setPaidAt(now);
            }
            order.setRefundStatus("partial_refunded");
            return;
        }
        if ("refunded".equals(nextStatus)) {
            order.setPaymentStatus("refunded");
            if (order.getPaidAt() == null) {
                order.setPaidAt(now);
            }
            order.setRefundStatus("refunded");
            return;
        }
        if ("cancelled".equals(nextStatus)) {
            order.setPaymentStatus("unpaid");
            order.setRefundStatus("none");
        }
    }

    private Order requireOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return order;
    }

    private Member requireMember(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        return member;
    }

    private Store requireStore(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new IllegalArgumentException("门店不存在");
        }
        return store;
    }

    private OrderStatus parseOrderStatus(String status) {
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("订单状态不合法");
        }
    }

    private String generateOrderNo(LocalDateTime now) {
        long suffix = Math.abs(System.nanoTime()) % 10000L;
        return "ORD" + now.format(ORDER_NO_FORMATTER) + String.format("%04d", suffix);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.contains(keyword);
    }

    private static class ProductSnapshot {
        private final CardProduct product;
        private final Integer quantity;
        private final BigDecimal lineAmount;

        private ProductSnapshot(CardProduct product, Integer quantity, BigDecimal lineAmount) {
            this.product = product;
            this.quantity = quantity;
            this.lineAmount = lineAmount;
        }
    }
}
