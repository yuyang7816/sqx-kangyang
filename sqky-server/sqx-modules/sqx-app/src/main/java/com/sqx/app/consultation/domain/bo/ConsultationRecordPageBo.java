package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 问诊记录分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ConsultationRecordPageBo extends PageParam {

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "状态：1分析中 2已诊断 3已预约")
    private Integer status;

    @Schema(description = "风险等级")
    private String riskLevel;
}
