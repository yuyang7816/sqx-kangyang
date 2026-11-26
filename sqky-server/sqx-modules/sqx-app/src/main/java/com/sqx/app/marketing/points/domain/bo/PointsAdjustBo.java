package com.sqx.app.marketing.points.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 管理端调整用户积分 */
@Data
public class PointsAdjustBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作：incr 增加 / decr 扣除")
    private String operator;

    @NotNull(message = "积分数不能为空")
    @Min(value = 1, message = "积分数须大于 0")
    @Schema(description = "变动积分数（正整数）")
    private Integer points;

    @Schema(description = "备注")
    private String remark;
}
