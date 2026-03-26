package com.future.message.infrastructure.persistence.mybatisplus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.message.infrastructure.persistence.mybatisplus.entity.DispatchTaskEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DispatchTaskMapper extends BaseMapper<DispatchTaskEntity> {
}
