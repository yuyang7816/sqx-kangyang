package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端实名审核
 */
@Data
public class RealnameAuditBO {

    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "审核结果：2通过 3驳回")
    @NotNull(message = "审核结果不能为空")
    private Integer realnameStatus;

    @Schema(description = "驳回原因（驳回时必填）")
    private String rejectReason;
}
