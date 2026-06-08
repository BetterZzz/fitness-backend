package com.fitness.api.store;

import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StoreService {

    private final StoreMapper storeMapper;

    public StoreService(StoreMapper storeMapper) {
        this.storeMapper = storeMapper;
    }

    public StoreResponse create(StoreCreateRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Store store = new Store();
        store.setBrandId(request.getBrandId());
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setPhone(request.getPhone());
        store.setStatus("active");
        store.setCreatedAt(now);
        store.setUpdatedAt(now);
        storeMapper.insert(store);
        return new StoreResponse(store);
    }

    public List<StoreResponse> list() {
        List<StoreResponse> stores = new ArrayList<StoreResponse>();
        for (Store store : storeMapper.selectList(null)) {
            stores.add(new StoreResponse(store));
        }
        return stores;
    }
}
