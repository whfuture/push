package com.future.message.infrastructure.persistence.mybatisplus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.message.infrastructure.persistence.mybatisplus.entity.CampaignEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CampaignMapper extends BaseMapper<CampaignEntity> {
}
