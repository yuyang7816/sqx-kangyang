package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** UniApp 收益明细 VO */
@Data
public class DistributionEarnItemVo {

    @Schema(description = "编号（页内序号）")
    private Long index;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "贡献用户头像")
    private String avatar;

    @Schema(description = "贡献用户昵称")
    private String nickname;

    @Schema(description = "奖励金额")
    private BigDecimal reward;

    @Schema(description = "层级：1一级 2二级")
    private Integer level;

    @Schema(description = "时间")
    private String createdAt;
}
