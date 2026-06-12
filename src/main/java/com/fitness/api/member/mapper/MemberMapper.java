package com.fitness.api.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitness.api.member.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
