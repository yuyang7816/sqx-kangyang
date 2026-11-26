package com.sqx.app.consultation.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consultation.domain.bo.ConsultationBookBo;
import com.sqx.app.consultation.domain.bo.ConsultationChatBo;
import com.sqx.app.consultation.domain.bo.ConsultationSubmitBo;
import com.sqx.app.consultation.domain.vo.*;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-AI问诊", description = "UniApp /app/consultation/*")
@RestController
@RequestMapping("/app/consultation")
public class AppConsultationController {

    @Resource
    private ConsultationService consultationService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "症状标签列表")
    @GetMapping("tags")
    public Result<List<SymptomTagVo>> tags() {
        return Result.success(consultationService.listEnabledTags());
    }

    @Operation(summary = "AI 问诊启动配置（问候语等）")
    @GetMapping("aiBootstrap")
    public Result<ConsultationAiBootstrapVo> aiBootstrap() {
        return Result.success(consultationService.aiBootstrap());
    }

    @Login
    @Operation(summary = "提交问诊")
    @PostMapping("submit")
    public Result<ConsultationSubmitVo> submit(@RequestAttribute Long userId,
                                               @RequestBody @Validated ConsultationSubmitBo bo) {
        return Result.success(consultationService.submit(userId, bo));
    }

    @Login
    @Operation(summary = "历史问诊记录")
    @GetMapping("history")
    public Result<AppPageVo<ConsultationHistoryVo>> history(@RequestAttribute Long userId,
                                                            @RequestParam(defaultValue = "1") Integer page,
                                                            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(consultationService.history(userId, page, limit));
    }

    @Login
    @Operation(summary = "问诊详情")
    @GetMapping("detail")
    public Result<ConsultationDetailVo> detail(@RequestAttribute Long userId,
                                               @RequestParam Long id) {
        return Result.success(consultationService.detail(userId, id));
    }

    @Login
    @Operation(summary = "多轮对话（AI占位）")
    @PostMapping("chat")
    public Result<ConsultationChatVo> chat(@RequestAttribute Long userId,
                                           @RequestBody @Validated ConsultationChatBo bo) {
        return Result.success(consultationService.chat(userId, bo));
    }

    @Login
    @Operation(summary = "医生列表及可预约时段（固定全天时段，按是否已约判断占用）")
    @GetMapping("doctors")
    public Result<List<DoctorVo>> doctors(@RequestParam(required = false) String date,
                                          @RequestParam(required = false) Long communityId,
                                          @RequestAttribute Long userId) {
        return Result.success(consultationService.listDoctorsWithSlots(date, resolveCommunityId(communityId, userId)));
    }

    @Login
    @Operation(summary = "预约医生")
    @PostMapping("book")
    public Result<ConsultationBookVo> book(@RequestAttribute Long userId,
                                           @RequestBody @Validated ConsultationBookBo bo) {
        return Result.success(consultationService.book(userId, bo));
    }

    @Login
    @Operation(summary = "我的预约")
    @GetMapping("myAppointments")
    public Result<AppPageVo<ConsultationAppointmentVo>> myAppointments(
            @RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(consultationService.myAppointments(userId, page, limit));
    }

    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
