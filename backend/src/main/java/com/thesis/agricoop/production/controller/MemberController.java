package com.thesis.agricoop.production.controller;

import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.dto.MemberCreateDTO;
import com.thesis.agricoop.production.dto.MemberUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.service.MemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public Result<List<CoopMember>> getAllMembers() {
        return Result.success("查询成功",memberService.getAllMembers());
    }
    @GetMapping("/{id}")
    public Result<CoopMember> getMember(@PathVariable Integer id) {
        return Result.success("查询成功",memberService.getMember(id));
    }
    @PostMapping
    public Result<Void> addMember(@RequestBody MemberCreateDTO memberDTO){
        memberService.addMember(memberDTO);
        return Result.success("添加成功",null);
    }
    @PutMapping("/{id}")
    public Result<Void> updateMember(@PathVariable Integer id,
                               @RequestBody MemberUpdateDTO memberDTO) {

        memberService.updateMember(id, memberDTO);
        return Result.success("修改成功",null);
    }
}
