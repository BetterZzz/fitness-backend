package com.fitness.api.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.api.member.mapper.MemberMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MemberService {

    private final MemberMapper memberMapper;
    private final StoreMapper storeMapper;

    public MemberService(MemberMapper memberMapper, StoreMapper storeMapper) {
        this.memberMapper = memberMapper;
        this.storeMapper = storeMapper;
    }

    public MemberResponse create(MemberCreateRequest request) {
        Store store = requireStore(request.getStoreId());
        ensurePhoneUnique(request.getPhone(), null);
        LocalDateTime now = LocalDateTime.now();
        Member member = new Member();
        member.setStoreId(request.getStoreId());
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setGender(request.getGender());
        member.setBirthday(request.getBirthday());
        member.setSource(request.getSource());
        member.setTags(request.getTags());
        member.setStatus(request.getStatus());
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        memberMapper.insert(member);
        return new MemberResponse(member, store.getName());
    }

    public List<MemberResponse> list(String keyword, String status, Long storeId) {
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<Member>()
                .orderByDesc(Member::getUpdatedAt);
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Member::getName, keyword).or().like(Member::getPhone, keyword));
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(Member::getStatus, status);
        }
        if (storeId != null) {
            queryWrapper.eq(Member::getStoreId, storeId);
        }
        List<Member> members = memberMapper.selectList(queryWrapper);
        Map<Long, String> storeNames = resolveStoreNames(members);
        List<MemberResponse> responses = new ArrayList<MemberResponse>();
        for (Member member : members) {
            responses.add(new MemberResponse(member, storeNames.get(member.getStoreId())));
        }
        return responses;
    }

    public MemberResponse update(Long id, MemberUpdateRequest request) {
        Store store = requireStore(request.getStoreId());
        Member member = requireMember(id);
        ensurePhoneUnique(request.getPhone(), id);
        member.setStoreId(request.getStoreId());
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setGender(request.getGender());
        member.setBirthday(request.getBirthday());
        member.setSource(request.getSource());
        member.setTags(request.getTags());
        member.setStatus(request.getStatus());
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
        return new MemberResponse(member, store.getName());
    }

    public MemberResponse updateStatus(Long id, MemberStatusUpdateRequest request) {
        Member member = requireMember(id);
        member.setStatus(request.getStatus());
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
        Store store = requireStore(member.getStoreId());
        return new MemberResponse(member, store.getName());
    }

    private Member requireMember(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        return member;
    }

    private Store requireStore(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new IllegalArgumentException("所属门店不存在");
        }
        return store;
    }

    private void ensurePhoneUnique(String phone, Long currentId) {
        Member existing = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getPhone, phone));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new IllegalArgumentException("手机号已存在");
        }
    }

    private Map<Long, String> resolveStoreNames(List<Member> members) {
        if (members.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> storeIds = new LinkedHashSet<Long>();
        for (Member member : members) {
            storeIds.add(member.getStoreId());
        }
        Map<Long, String> storeNames = new HashMap<Long, String>();
        for (Store store : storeMapper.selectBatchIds(storeIds)) {
            storeNames.put(store.getId(), store.getName());
        }
        return storeNames;
    }
}
