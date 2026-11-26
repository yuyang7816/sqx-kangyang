package com.sqx.app.consultation.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.consultation.domain.bo.*;
import com.sqx.app.consultation.domain.vo.*;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-AI问诊", description = "管理端症状库/药品库/问诊记录/AI参数/医生排班")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/consultation")
public class AdminConsultationController {

    @Resource
    private ConsultationService consultationService;

    @Operation(summary = "症状标签分页")
    @PostMapping("symptomTag/page")
    public Result<IPage<SymptomTagAdminVo>> symptomTagPage(@RequestBody @Validated SymptomTagPageBo bo) {
        return Result.success(consultationService.adminSymptomTagPage(bo));
    }

    @Operation(summary = "症状标签详情")
    @PostMapping("symptomTag/info")
    public Result<SymptomTagAdminVo> symptomTagInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminSymptomTagInfo(bo));
    }

    @Operation(summary = "新增症状标签")
    @PostMapping("symptomTag/save")
    public Result<Void> symptomTagSave(@RequestBody @Validated SymptomTagSaveBo bo) {
        consultationService.adminSymptomTagSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新症状标签")
    @PostMapping("symptomTag/update")
    public Result<Void> symptomTagUpdate(@RequestBody @Validated SymptomTagSaveBo bo) {
        consultationService.adminSymptomTagUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除症状标签")
    @PostMapping("symptomTag/delete")
    public Result<Void> symptomTagDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminSymptomTagDelete(bo);
        return Result.success();
    }

    @Operation(summary = "药品分页")
    @PostMapping("drug/page")
    public Result<IPage<DrugAdminVo>> drugPage(@RequestBody @Validated DrugPageBo bo) {
        return Result.success(consultationService.adminDrugPage(bo));
    }

    @Operation(summary = "药品详情")
    @PostMapping("drug/info")
    public Result<DrugAdminVo> drugInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminDrugInfo(bo));
    }

    @Operation(summary = "新增药品")
    @PostMapping("drug/save")
    public Result<Void> drugSave(@RequestBody @Validated DrugSaveBo bo) {
        consultationService.adminDrugSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新药品")
    @PostMapping("drug/update")
    public Result<Void> drugUpdate(@RequestBody @Validated DrugSaveBo bo) {
        consultationService.adminDrugUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除药品")
    @PostMapping("drug/delete")
    public Result<Void> drugDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminDrugDelete(bo);
        return Result.success();
    }

    @Operation(summary = "问诊记录分页")
    @PostMapping("record/page")
    public Result<IPage<ConsultationRecordVo>> recordPage(@RequestBody @Validated ConsultationRecordPageBo bo) {
        return Result.success(consultationService.adminRecordPage(bo));
    }

    @Operation(summary = "问诊记录详情")
    @PostMapping("record/info")
    public Result<ConsultationRecordVo> recordInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminRecordInfo(bo));
    }

    @Operation(summary = "问诊医患聊天记录")
    @PostMapping("record/chatList")
    public Result<java.util.List<ConsultChatAdminVo>> recordChatList(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminConsultChatList(bo));
    }

    @Operation(summary = "AI参数分页")
    @PostMapping("aiConfig/page")
    public Result<IPage<ConsultationAiConfigVo>> aiConfigPage(@RequestBody @Validated ConsultationAiConfigPageBo bo) {
        return Result.success(consultationService.adminAiConfigPage(bo));
    }

    @Operation(summary = "AI参数详情")
    @PostMapping("aiConfig/info")
    public Result<ConsultationAiConfigVo> aiConfigInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminAiConfigInfo(bo));
    }

    @Operation(summary = "新增AI参数")
    @PostMapping("aiConfig/save")
    public Result<Void> aiConfigSave(@RequestBody @Validated ConsultationAiConfigSaveBo bo) {
        consultationService.adminAiConfigSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新AI参数")
    @PostMapping("aiConfig/update")
    public Result<Void> aiConfigUpdate(@RequestBody @Validated ConsultationAiConfigSaveBo bo) {
        consultationService.adminAiConfigUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除AI参数")
    @PostMapping("aiConfig/delete")
    public Result<Void> aiConfigDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminAiConfigDelete(bo);
        return Result.success();
    }

    @Operation(summary = "医生分页")
    @PostMapping("doctor/page")
    public Result<IPage<DoctorAdminVo>> doctorPage(@RequestBody @Validated DoctorPageBo bo) {
        return Result.success(consultationService.adminDoctorPage(bo));
    }

    @Operation(summary = "医生详情")
    @PostMapping("doctor/info")
    public Result<DoctorAdminVo> doctorInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminDoctorInfo(bo));
    }

    @Operation(summary = "新增医生")
    @PostMapping("doctor/save")
    public Result<Void> doctorSave(@RequestBody @Validated DoctorSaveBo bo) {
        consultationService.adminDoctorSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新医生")
    @PostMapping("doctor/update")
    public Result<Void> doctorUpdate(@RequestBody @Validated DoctorSaveBo bo) {
        consultationService.adminDoctorUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除医生")
    @PostMapping("doctor/delete")
    public Result<Void> doctorDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminDoctorDelete(bo);
        return Result.success();
    }

    @Operation(summary = "医生排班分页")
    @PostMapping("doctorSchedule/page")
    public Result<IPage<DoctorScheduleAdminVo>> schedulePage(@RequestBody @Validated DoctorSchedulePageBo bo) {
        return Result.success(consultationService.adminSchedulePage(bo));
    }

    @Operation(summary = "医生排班详情")
    @PostMapping("doctorSchedule/info")
    public Result<DoctorScheduleAdminVo> scheduleInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminScheduleInfo(bo));
    }

    @Operation(summary = "新增医生排班")
    @PostMapping("doctorSchedule/save")
    public Result<Void> scheduleSave(@RequestBody @Validated DoctorScheduleSaveBo bo) {
        consultationService.adminScheduleSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新医生排班")
    @PostMapping("doctorSchedule/update")
    public Result<Void> scheduleUpdate(@RequestBody @Validated DoctorScheduleSaveBo bo) {
        consultationService.adminScheduleUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除医生排班")
    @PostMapping("doctorSchedule/delete")
    public Result<Void> scheduleDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminScheduleDelete(bo);
        return Result.success();
    }

    @Operation(summary = "医生休息/停诊分页")
    @PostMapping("doctorLeave/page")
    public Result<IPage<DoctorLeaveAdminVo>> leavePage(@RequestBody @Validated DoctorLeavePageBo bo) {
        return Result.success(consultationService.adminLeavePage(bo));
    }

    @Operation(summary = "医生休息/停诊详情")
    @PostMapping("doctorLeave/info")
    public Result<DoctorLeaveAdminVo> leaveInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(consultationService.adminLeaveInfo(bo));
    }

    @Operation(summary = "医生休息/停诊冲突预检")
    @PostMapping("doctorLeave/conflictCheck")
    public Result<DoctorLeaveConflictVo> leaveConflictCheck(@RequestBody @Validated DoctorLeaveSaveBo bo) {
        return Result.success(consultationService.adminLeaveConflictCheck(bo));
    }

    @Operation(summary = "新增医生休息/停诊")
    @PostMapping("doctorLeave/save")
    public Result<DoctorLeaveSaveResultVo> leaveSave(@RequestBody @Validated DoctorLeaveSaveBo bo) {
        return Result.success(consultationService.adminLeaveSave(bo));
    }

    @Operation(summary = "更新医生休息/停诊")
    @PostMapping("doctorLeave/update")
    public Result<DoctorLeaveSaveResultVo> leaveUpdate(@RequestBody @Validated DoctorLeaveSaveBo bo) {
        return Result.success(consultationService.adminLeaveUpdate(bo));
    }

    @Operation(summary = "删除医生休息/停诊")
    @PostMapping("doctorLeave/delete")
    public Result<Void> leaveDelete(@RequestBody @Validated IdBo bo) {
        consultationService.adminLeaveDelete(bo);
        return Result.success();
    }
}
