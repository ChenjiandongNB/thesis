package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.production.dto.MemberCreateDTO;
import com.thesis.agricoop.production.dto.MemberQueryDTO;
import com.thesis.agricoop.production.dto.MemberUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.mapper.MemberMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService {

    private final MemberMapper memberMapper;

    public MemberService(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }
    public Page<CoopMember> getAllMembers(MemberQueryDTO queryDTO) {

        String name = queryDTO.getName();
        Integer age = queryDTO.getAge();
        String phone = queryDTO.getPhone();
        String memberNo = queryDTO.getMemberNo();
        Integer pageNum = queryDTO.getPageNum();
        Integer pageSize = queryDTO.getPageSize();

        // 2. 创建分页对象
        Page<CoopMember> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<CoopMember> wrapper = new LambdaQueryWrapper<>();

        wrapper.like(StringUtils.hasText(name), CoopMember::getName, name)
                .eq(age != null, CoopMember::getAge, age)
                .like(StringUtils.hasText(phone), CoopMember::getPhone, phone)
                .eq(StringUtils.hasText(memberNo), CoopMember::getMemberNo, memberNo)
                .orderByDesc(CoopMember::getId);

        return memberMapper.selectPage(page,wrapper);
    }
    //按id查询人员
    public CoopMember getMember(Integer id){
        // 判断传入的参数是否合法
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "社员ID必须大于0"
            );
        }

        // 根据ID查询社员
        CoopMember member = memberMapper.selectById(id);

        // 判断社员是否存在
        if (member == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "该社员不存在"
            );
        }

        return member;
    }
    //添加人员
    public void addMember(MemberCreateDTO memberDTO){
        CoopMember member = new CoopMember();
        BeanUtils.copyProperties(memberDTO, member);
        if (memberMapper.countByMemberNo(member.getMemberNo()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "社员编号已存在"
            );
        }
        memberMapper.insert(member);
    }
    //修改人员
    public void updateMember(Integer id, MemberUpdateDTO memberDto){
        //
        if (memberDto.getName() == null
                && memberDto.getAge() == null
                && memberDto.getPhone() == null
                && memberDto.getAddress() == null
                && memberDto.getJoinDate() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "请至少填写一个需要修改的字段"
            );
        }
        // 1. 判断社员是否存在
        getMember(id);

        // 2. 创建新的实体对象
        CoopMember member = new CoopMember();

        // 3. 复制前端传入的数据
        BeanUtils.copyProperties(memberDto, member);

        // 4. 设置需要修改的社员ID
        member.setId(id);

        // 6. 更新数据库
        memberMapper.updateById(member);
    }
    //删除成员
    public void deleteMember(Integer id){
        getMember(id);
        memberMapper.deleteById(id);
    }
}
