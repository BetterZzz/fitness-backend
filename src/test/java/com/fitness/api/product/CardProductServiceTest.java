package com.fitness.api.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitness.api.product.mapper.CardProductMapper;
import com.fitness.api.product.mapper.CardProductStoreMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardProductServiceTest {

    @Mock
    private CardProductMapper cardProductMapper;

    @Mock
    private CardProductStoreMapper cardProductStoreMapper;

    @Mock
    private StoreMapper storeMapper;

    @InjectMocks
    private CardProductService cardProductService;

    @Test
    void rejectsInvalidStoreScopeOnCreate() {
        when(storeMapper.selectList(any())).thenReturn(Collections.singletonList(storeFixture()));

        CardProductCreateRequest request = new CardProductCreateRequest();
        request.setName("12 月会员卡");
        request.setType("membership_card");
        request.setPrice(new BigDecimal("1999.00"));
        request.setValidDays(365);
        request.setBenefits("可使用器械区和团课预约");
        request.setStoreIds(Arrays.asList(1L, 99L));
        request.setCrossStore(Boolean.TRUE);
        request.setReviewRequired(Boolean.FALSE);
        request.setStatus("active");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> cardProductService.create(request));

        assertEquals("存在无效门店", exception.getMessage());
        verify(cardProductMapper, never()).insert(any(CardProduct.class));
    }

    @Test
    void rejectsEmptyStoreScopeOnCreate() {
        CardProductCreateRequest request = new CardProductCreateRequest();
        request.setName("12 月会员卡");
        request.setType("membership_card");
        request.setPrice(new BigDecimal("1999.00"));
        request.setValidDays(365);
        request.setStoreIds(Collections.<Long>emptyList());
        request.setCrossStore(Boolean.TRUE);
        request.setReviewRequired(Boolean.FALSE);
        request.setStatus("active");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> cardProductService.create(request));

        assertEquals("至少选择一个适用门店", exception.getMessage());
        verify(cardProductMapper, never()).insert(any(CardProduct.class));
    }

    private Store storeFixture() {
        Store store = new Store();
        store.setId(1L);
        store.setBrandId("brand_default");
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
