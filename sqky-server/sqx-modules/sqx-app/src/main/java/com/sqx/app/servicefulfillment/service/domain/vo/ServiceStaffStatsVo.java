package com.sqx.app.servicefulfillment.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "服务人员评价均分")
public class ServiceStaffStatsVo {

    @Schema(description = "服务人员姓名")
    private String staffName;

    @Schema(description = "服务人员电话")
    private String staffPhone;

    @Schema(description = "派单次数")
    private Integer bookingCount;

    @Schema(description = "已评价次数")
    private Integer reviewCount;

    @Schema(description = "评分均分（1-5，保留1位小数）")
    private BigDecimal avgScore;
}
