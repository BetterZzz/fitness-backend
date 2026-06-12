package com.fitness.api.member;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitness.api.member.mapper.MemberMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private StoreMapper storeMapper;

    @InjectMocks
    private MemberService memberService;

    @Test
    void rejectsDuplicatePhoneOnCreate() {
        Member existingMember = memberFixture();
        Store store = storeFixture();
        when(storeMapper.selectById(1L)).thenReturn(store);
        when(memberMapper.selectOne(any())).thenReturn(existingMember);

        MemberCreateRequest request = new MemberCreateRequest();
        request.setStoreId(1L);
        request.setName("新会员");
        request.setPhone("13800138000");
        request.setGender("female");
        request.setBirthday(LocalDate.of(1995, 8, 8));
        request.setSource("小红书");
        request.setTags("瑜伽");
        request.setStatus("active");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> memberService.create(request));

        assertEquals("手机号已存在", exception.getMessage());
        verify(memberMapper, never()).insert(any(Member.class));
    }

    @Test
    void rejectsMissingStoreOnCreate() {
        when(storeMapper.selectById(999L)).thenReturn(null);

        MemberCreateRequest request = new MemberCreateRequest();
        request.setStoreId(999L);
        request.setName("新会员");
        request.setPhone("13900139000");
        request.setGender("unknown");
        request.setStatus("active");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> memberService.create(request));

        assertEquals("所属门店不存在", exception.getMessage());
        verify(memberMapper, never()).insert(any(Member.class));
    }

    private Member memberFixture() {
        Member member = new Member();
        member.setId(1L);
        member.setStoreId(1L);
        member.setName("李晨");
        member.setPhone("13800138000");
        member.setGender("male");
        member.setBirthday(LocalDate.of(1992, 6, 18));
        member.setSource("抖音");
        member.setTags("减脂,私教意向");
        member.setStatus("active");
        member.setCreatedAt(LocalDateTime.now());
        member.setUpdatedAt(LocalDateTime.now());
        return member;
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
