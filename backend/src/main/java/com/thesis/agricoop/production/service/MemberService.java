package com.thesis.agricoop.production.service;

import com.thesis.agricoop.production.dto.MemberCreateDTO;
import com.thesis.agricoop.production.dto.MemberUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.mapper.MemberMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MemberService {

    private final MemberMapper memberMapper;

    public MemberService(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }
    //查询所有人员
    public List<CoopMember> getAllMembers() {
        return memberMapper.selectList(null);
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
        if(member.getMemberNo() == null || member.getMemberNo().isBlank()||member.getMemberNo().length()>30){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "员工编号不能为空，不能大于30个字符"
            );
        }
        if (member.getName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "社员姓名不能为空"
            );
        }
        validateMember(member);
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

        // 5. 校验前端传入的数据
        validateMember(member);

        // 6. 更新数据库
        memberMapper.updateById(member);
    }
    //
    private void validateMember(CoopMember member) {

        String name = member.getName();
        Integer age = member.getAge();
        String phone = member.getPhone();
        String address = member.getAddress();

        if (name != null && (name.isBlank() || name.length() > 50)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "姓名不能为空且不能超过50个字符"
            );
        }

        if (age != null && age < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "年龄不能小于0"
            );
        }

        if (phone != null && !phone.matches("[0-9]{11}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "手机号必须为11位数字"
            );
        }

        if (address != null && address.length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "地址不能超过50个字符"
            );
        }
    }
}
