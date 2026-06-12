package com.fitness.api.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitness.api.order.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
