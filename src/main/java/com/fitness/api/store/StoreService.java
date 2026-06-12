package com.fitness.api.store;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class StoreService {

    private final StoreMapper storeMapper;

    public StoreService(StoreMapper storeMapper) {
        this.storeMapper = storeMapper;
    }

    public StoreResponse create(StoreCreateRequest request) {
        ensureCodeUnique(request.getCode(), null);
        LocalDateTime now = LocalDateTime.now();
        Store store = new Store();
        store.setBrandId(request.getBrandId());
        store.setCode(request.getCode());
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setPhone(request.getPhone());
        store.setBusinessHours(request.getBusinessHours());
        store.setCapacity(request.getCapacity());
        store.setStatus(request.getStatus());
        store.setCreatedAt(now);
        store.setUpdatedAt(now);
        storeMapper.insert(store);
        return new StoreResponse(store);
    }

    public List<StoreResponse> list(String name, String status) {
        LambdaQueryWrapper<Store> queryWrapper = new LambdaQueryWrapper<Store>()
                .orderByDesc(Store::getUpdatedAt);
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Store::getName, name);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(Store::getStatus, status);
        }
        List<StoreResponse> stores = new ArrayList<StoreResponse>();
        for (Store store : storeMapper.selectList(queryWrapper)) {
            stores.add(new StoreResponse(store));
        }
        return stores;
    }

    public StoreResponse update(Long id, StoreUpdateRequest request) {
        Store store = requireStore(id);
        ensureCodeUnique(request.getCode(), id);
        store.setBrandId(request.getBrandId());
        store.setCode(request.getCode());
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setPhone(request.getPhone());
        store.setBusinessHours(request.getBusinessHours());
        store.setCapacity(request.getCapacity());
        store.setStatus(request.getStatus());
        store.setUpdatedAt(LocalDateTime.now());
        storeMapper.updateById(store);
        return new StoreResponse(store);
    }

    public StoreResponse updateStatus(Long id, StoreStatusUpdateRequest request) {
        Store store = requireStore(id);
        store.setStatus(request.getStatus());
        store.setUpdatedAt(LocalDateTime.now());
        storeMapper.updateById(store);
        return new StoreResponse(store);
    }

    private Store requireStore(Long id) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new IllegalArgumentException("门店不存在");
        }
        return store;
    }

    private void ensureCodeUnique(String code, Long currentId) {
        Store existing = storeMapper.selectOne(new LambdaQueryWrapper<Store>().eq(Store::getCode, code));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new IllegalArgumentException("门店编码已存在");
        }
    }
}
