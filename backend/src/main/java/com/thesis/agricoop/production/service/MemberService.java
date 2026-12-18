package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.IdValidator;
import com.thesis.agricoop.production.dto.MemberCreateDTO;
import com.thesis.agricoop.production.dto.MemberQueryDTO;
import com.thesis.agricoop.production.dto.MemberUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.mapper.MemberMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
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
    public CoopMember getMember(Integer id) {
        IdValidator.validate(id);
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
        try {
            memberMapper.insert(member);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "社员编号已存在"
            );
        }
    }

    public CoopMember updateMember(Integer id, MemberUpdateDTO memberDto) {
        if (memberDto.getName() == null
                && memberDto.getAge() == null
                && memberDto.getPhone() == null
                && memberDto.getAddress() == null
                && memberDto.getJoinDate() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "请至少填写一个需要修改的字段"
            );
        }
        IdValidator.validate(id);

        CoopMember member = new CoopMember();
        BeanUtils.copyProperties(memberDto, member);
        member.setId(id);

        int rows = memberMapper.updateById(member);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "该社员不存在");
        }
        return getMember(id);
    }

    public void deleteMember(Integer id) {
        IdValidator.validate(id);
        int rows = memberMapper.deleteById(id);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "该社员不存在");
        }
    }
}
