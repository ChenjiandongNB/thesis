package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.thesis.agricoop.production.entity.CoopMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<CoopMember> {
}
