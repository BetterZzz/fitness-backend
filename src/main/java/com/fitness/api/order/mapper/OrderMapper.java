package com.fitness.api.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitness.api.order.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
