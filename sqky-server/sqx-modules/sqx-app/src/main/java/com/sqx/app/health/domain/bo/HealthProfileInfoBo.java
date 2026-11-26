package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 健康档案详情查询 */
@Data
public class HealthProfileInfoBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "档案ID")
    private Long id;
}
