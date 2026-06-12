package com.fitness.api.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.api.product.mapper.CardProductMapper;
import com.fitness.api.product.mapper.CardProductStoreMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CardProductService {

    private final CardProductMapper cardProductMapper;
    private final CardProductStoreMapper cardProductStoreMapper;
    private final StoreMapper storeMapper;

    public CardProductService(CardProductMapper cardProductMapper,
                              CardProductStoreMapper cardProductStoreMapper,
                              StoreMapper storeMapper) {
        this.cardProductMapper = cardProductMapper;
        this.cardProductStoreMapper = cardProductStoreMapper;
        this.storeMapper = storeMapper;
    }

    public CardProductResponse create(CardProductCreateRequest request) {
        validateStores(request.getStoreIds());
        LocalDateTime now = LocalDateTime.now();
        CardProduct product = new CardProduct();
        product.setName(request.getName());
        product.setType(request.getType());
        product.setPrice(request.getPrice());
        product.setValidDays(request.getValidDays());
        product.setBenefits(request.getBenefits());
        product.setCrossStore(request.getCrossStore());
        product.setReviewRequired(request.getReviewRequired());
        product.setStatus(request.getStatus());
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        cardProductMapper.insert(product);
        syncStoreRelations(product.getId(), request.getStoreIds());
        return buildResponse(product, request.getStoreIds());
    }

    public List<CardProductResponse> list(String name, String type, String status) {
        LambdaQueryWrapper<CardProduct> queryWrapper = new LambdaQueryWrapper<CardProduct>()
                .orderByDesc(CardProduct::getUpdatedAt);
        if (StringUtils.hasText(name)) {
            queryWrapper.like(CardProduct::getName, name);
        }
        if (StringUtils.hasText(type)) {
            queryWrapper.eq(CardProduct::getType, type);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(CardProduct::getStatus, status);
        }
        List<CardProduct> products = cardProductMapper.selectList(queryWrapper);
        if (products.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<Long>> productStoreIds = loadProductStoreIds(products);
        Map<Long, String> storeNames = loadStoreNames(new ArrayList<List<Long>>(productStoreIds.values()));
        List<CardProductResponse> responses = new ArrayList<CardProductResponse>();
        for (CardProduct product : products) {
            List<Long> storeIds = productStoreIds.get(product.getId());
            responses.add(new CardProductResponse(product, storeIds, resolveStoreNames(storeIds, storeNames)));
        }
        return responses;
    }

    public CardProductResponse update(Long id, CardProductUpdateRequest request) {
        validateStores(request.getStoreIds());
        CardProduct product = requireProduct(id);
        product.setName(request.getName());
        product.setType(request.getType());
        product.setPrice(request.getPrice());
        product.setValidDays(request.getValidDays());
        product.setBenefits(request.getBenefits());
        product.setCrossStore(request.getCrossStore());
        product.setReviewRequired(request.getReviewRequired());
        product.setStatus(request.getStatus());
        product.setUpdatedAt(LocalDateTime.now());
        cardProductMapper.updateById(product);
        syncStoreRelations(id, request.getStoreIds());
        return buildResponse(product, request.getStoreIds());
    }

    public CardProductResponse updateStatus(Long id, CardProductStatusUpdateRequest request) {
        CardProduct product = requireProduct(id);
        product.setStatus(request.getStatus());
        product.setUpdatedAt(LocalDateTime.now());
        cardProductMapper.updateById(product);
        List<Long> storeIds = loadStoreIdsByProductId(id);
        return buildResponse(product, storeIds);
    }

    private CardProduct requireProduct(Long id) {
        CardProduct product = cardProductMapper.selectById(id);
        if (product == null) {
            throw new IllegalArgumentException("卡项不存在");
        }
        return product;
    }

    private void validateStores(List<Long> storeIds) {
        Set<Long> uniqueIds = new LinkedHashSet<Long>(storeIds);
        if (uniqueIds.isEmpty()) {
            throw new IllegalArgumentException("至少选择一个适用门店");
        }
        List<Store> stores = storeMapper.selectList(new LambdaQueryWrapper<Store>().in(Store::getId, uniqueIds));
        if (stores.size() != uniqueIds.size()) {
            throw new IllegalArgumentException("存在无效门店");
        }
    }

    private void syncStoreRelations(Long productId, List<Long> storeIds) {
        cardProductStoreMapper.delete(new LambdaQueryWrapper<CardProductStore>().eq(CardProductStore::getProductId, productId));
        for (Long storeId : new LinkedHashSet<Long>(storeIds)) {
            CardProductStore relation = new CardProductStore();
            relation.setProductId(productId);
            relation.setStoreId(storeId);
            cardProductStoreMapper.insert(relation);
        }
    }

    private CardProductResponse buildResponse(CardProduct product, List<Long> storeIds) {
        Map<Long, String> storeNames = loadStoreNames(Collections.singletonList(storeIds));
        return new CardProductResponse(product, storeIds, resolveStoreNames(storeIds, storeNames));
    }

    private Map<Long, List<Long>> loadProductStoreIds(List<CardProduct> products) {
        Set<Long> productIds = new LinkedHashSet<Long>();
        for (CardProduct product : products) {
            productIds.add(product.getId());
        }
        List<CardProductStore> relations = cardProductStoreMapper.selectList(
                new LambdaQueryWrapper<CardProductStore>()
                        .in(CardProductStore::getProductId, productIds)
                        .orderByAsc(CardProductStore::getId)
        );
        Map<Long, List<Long>> productStoreIds = new LinkedHashMap<Long, List<Long>>();
        for (CardProduct product : products) {
            productStoreIds.put(product.getId(), new ArrayList<Long>());
        }
        for (CardProductStore relation : relations) {
            List<Long> storeIds = productStoreIds.get(relation.getProductId());
            if (storeIds != null) {
                storeIds.add(relation.getStoreId());
            }
        }
        return productStoreIds;
    }

    private List<Long> loadStoreIdsByProductId(Long productId) {
        List<CardProductStore> relations = cardProductStoreMapper.selectList(
                new LambdaQueryWrapper<CardProductStore>()
                        .eq(CardProductStore::getProductId, productId)
                        .orderByAsc(CardProductStore::getId)
        );
        List<Long> storeIds = new ArrayList<Long>();
        for (CardProductStore relation : relations) {
            storeIds.add(relation.getStoreId());
        }
        return storeIds;
    }

    private Map<Long, String> loadStoreNames(List<List<Long>> storeIdGroups) {
        Set<Long> storeIds = new LinkedHashSet<Long>();
        for (List<Long> group : storeIdGroups) {
            storeIds.addAll(group);
        }
        if (storeIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Store> stores = storeMapper.selectList(new LambdaQueryWrapper<Store>().in(Store::getId, storeIds));
        Map<Long, String> storeNames = new HashMap<Long, String>();
        for (Store store : stores) {
            storeNames.put(store.getId(), store.getName());
        }
        return storeNames;
    }

    private List<String> resolveStoreNames(List<Long> storeIds, Map<Long, String> storeNames) {
        List<String> names = new ArrayList<String>();
        for (Long storeId : storeIds) {
            String name = storeNames.get(storeId);
            if (name != null) {
                names.add(name);
            }
        }
        return names;
    }
}
