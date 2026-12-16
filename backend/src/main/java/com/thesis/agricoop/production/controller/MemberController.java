package com.thesis.agricoop.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.dto.MemberCreateDTO;
import com.thesis.agricoop.production.dto.MemberQueryDTO;
import com.thesis.agricoop.production.dto.MemberUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public Result<Page<CoopMember>> getAllMembers(
            @Valid @ModelAttribute MemberQueryDTO queryDTO) {

        return Result.success("查询成功",
                memberService.getAllMembers(queryDTO));
    }
    @GetMapping("/{id}")
    public Result<CoopMember> getMember(@PathVariable Integer id) {
        return Result.success("查询成功",memberService.getMember(id));
    }
    @PostMapping
    public Result<Void> addMember(@Valid @RequestBody MemberCreateDTO memberDTO){
        memberService.addMember(memberDTO);
        return Result.success("添加成功",null);
    }
    @PutMapping("/{id}")
    public Result<Void> updateMember(@PathVariable Integer id,
                               @Valid @RequestBody MemberUpdateDTO memberDTO) {

        memberService.updateMember(id, memberDTO);
        return Result.success("修改成功",null);
    }
    @DeleteMapping("/{id}")
    public Result<Void> deleteMember(@PathVariable Integer id){
        memberService.deleteMember(id);
        return Result.success("删除成功",null);
    }
}
