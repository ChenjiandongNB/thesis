package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.thesis.agricoop.production.entity.CoopMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MemberMapper extends BaseMapper<CoopMember> {
    @Select("SELECT COUNT(*) FROM coop_member WHERE member_no = #{memberNo}")
    int countByMemberNo(@Param("memberNo") String memberNo);

}