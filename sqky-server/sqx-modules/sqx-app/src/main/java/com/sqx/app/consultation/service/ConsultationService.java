package com.sqx.app.consultation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consultation.domain.bo.*;
import com.sqx.app.consultation.domain.vo.*;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.List;

/** AI 问诊业务服务 */
public interface ConsultationService {

    List<SymptomTagVo> listEnabledTags();

    /** 居民端 AI 聊天页启动配置（问候语等） */
    ConsultationAiBootstrapVo aiBootstrap();

    ConsultationSubmitVo submit(Long userId, ConsultationSubmitBo bo);

    AppPageVo<ConsultationHistoryVo> history(Long userId, Integer page, Integer limit);

    ConsultationDetailVo detail(Long userId, Long id);

    ConsultationChatVo chat(Long userId, ConsultationChatBo bo);

    List<DoctorVo> listDoctorsWithSlots(String date, Long communityId);

    ConsultationBookVo book(Long userId, ConsultationBookBo bo);

    /** 支付成功：预约单待支付 → 已预约 */
    void onPaymentSuccess(String orderNo);

    /** 待付款订单取消：释放预约占号 */
    void onOrderCancelled(String orderNo);

    /**
     * 医生完成问诊后入账：按佣金比例写入可提现余额（幂等）
     */
    void settleDoctorIncomeOnComplete(Long consultId);

    /** 我的医生预约列表 */
    AppPageVo<ConsultationAppointmentVo> myAppointments(Long userId, Integer page, Integer limit);

    DrugDetailVo drugDetail(Long drugId);

    IPage<SymptomTagAdminVo> adminSymptomTagPage(SymptomTagPageBo bo);

    SymptomTagAdminVo adminSymptomTagInfo(IdBo bo);

    void adminSymptomTagSave(SymptomTagSaveBo bo);

    void adminSymptomTagUpdate(SymptomTagSaveBo bo);

    void adminSymptomTagDelete(IdBo bo);

    IPage<DrugAdminVo> adminDrugPage(DrugPageBo bo);

    DrugAdminVo adminDrugInfo(IdBo bo);

    void adminDrugSave(DrugSaveBo bo);

    void adminDrugUpdate(DrugSaveBo bo);

    void adminDrugDelete(IdBo bo);

    IPage<ConsultationRecordVo> adminRecordPage(ConsultationRecordPageBo bo);

    ConsultationRecordVo adminRecordInfo(IdBo bo);

    /** 管理端：查看某次问诊的医患聊天记录 */
    List<ConsultChatAdminVo> adminConsultChatList(IdBo bo);

    IPage<ConsultationAiConfigVo> adminAiConfigPage(ConsultationAiConfigPageBo bo);

    ConsultationAiConfigVo adminAiConfigInfo(IdBo bo);

    void adminAiConfigSave(ConsultationAiConfigSaveBo bo);

    void adminAiConfigUpdate(ConsultationAiConfigSaveBo bo);

    void adminAiConfigDelete(IdBo bo);

    IPage<DoctorAdminVo> adminDoctorPage(DoctorPageBo bo);

    DoctorAdminVo adminDoctorInfo(IdBo bo);

    void adminDoctorSave(DoctorSaveBo bo);

    void adminDoctorUpdate(DoctorSaveBo bo);

    void adminDoctorDelete(IdBo bo);

    IPage<DoctorScheduleAdminVo> adminSchedulePage(DoctorSchedulePageBo bo);

    DoctorScheduleAdminVo adminScheduleInfo(IdBo bo);

    void adminScheduleSave(DoctorScheduleSaveBo bo);

    void adminScheduleUpdate(DoctorScheduleSaveBo bo);

    void adminScheduleDelete(IdBo bo);

    IPage<DoctorLeaveAdminVo> adminLeavePage(DoctorLeavePageBo bo);

    DoctorLeaveAdminVo adminLeaveInfo(IdBo bo);

    /** 预检停诊时段已有预约数量 */
    DoctorLeaveConflictVo adminLeaveConflictCheck(DoctorLeaveSaveBo bo);

    DoctorLeaveSaveResultVo adminLeaveSave(DoctorLeaveSaveBo bo);

    DoctorLeaveSaveResultVo adminLeaveUpdate(DoctorLeaveSaveBo bo);

    void adminLeaveDelete(IdBo bo);
}
