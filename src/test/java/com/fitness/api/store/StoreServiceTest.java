package com.fitness.api.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private StoreMapper storeMapper;

    @InjectMocks
    private StoreService storeService;

    @Test
    void rejectsDuplicateStoreCodeOnCreate() {
        Store existingStore = storeFixture();
        when(storeMapper.selectOne(any())).thenReturn(existingStore);

        StoreCreateRequest request = new StoreCreateRequest();
        request.setBrandId("brand_1");
        request.setCode("SH-JA-001");
        request.setName("重复门店");
        request.setAddress("上海市静安区南京西路 100 号");
        request.setPhone("021-88889999");
        request.setBusinessHours("06:00-23:00");
        request.setCapacity(300);
        request.setStatus("active");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> storeService.create(request));

        assertEquals("门店编码已存在", exception.getMessage());
        verify(storeMapper, never()).insert(any(Store.class));
    }

    @Test
    void updatesStoreStatus() {
        Store store = storeFixture();
        when(storeMapper.selectById(1L)).thenReturn(store);

        StoreStatusUpdateRequest request = new StoreStatusUpdateRequest();
        request.setStatus("inactive");

        StoreResponse response = storeService.updateStatus(1L, request);

        assertEquals("inactive", response.getStatus());
        verify(storeMapper).updateById(store);
    }

    private Store storeFixture() {
        Store store = new Store();
        store.setId(1L);
        store.setBrandId("brand_1");
        store.setCode("SH-JA-001");
        store.setName("上海静安旗舰店");
        store.setAddress("上海市静安区南京西路 100 号");
        store.setPhone("021-88889999");
        store.setBusinessHours("06:00-23:00");
        store.setCapacity(300);
        store.setStatus("active");
        store.setCreatedAt(LocalDateTime.now());
        store.setUpdatedAt(LocalDateTime.now());
        return store;
    }
}
