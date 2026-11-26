package com.sqx.app.mallcommerce.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 售后审核 BO
 */
@Data
public class AftersaleAuditBo {

    @Schema(description = "售后ID")
    private Long id;

    @Schema(description = "是否同意")
    private Boolean approved;

    @Schema(description = "审核备注")
    private String auditRemark;
}
