package com.thesis.agricoop.production.service;

import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.mapper.MemberMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberMapper memberMapper;

    public MemberService(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    public List<CoopMember> getAllMembers() {
        return memberMapper.selectList(null);
    }
}
