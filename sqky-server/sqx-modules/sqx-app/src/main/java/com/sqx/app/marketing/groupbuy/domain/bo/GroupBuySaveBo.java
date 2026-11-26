package com.sqx.app.marketing.groupbuy.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GroupBuySaveBo {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "类型：group/seckill")
    private String type;

    @Schema(description = "关联商品ID")
    private Long productId;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "原价")
    private BigDecimal originalPrice;

    @Schema(description = "拼团价")
    private BigDecimal groupPrice;

    @Schema(description = "秒杀价")
    private BigDecimal seckillPrice;

    @Schema(description = "成团人数")
    private Integer groupSize;

    @Schema(description = "秒杀总量")
    private Integer seckillTotal;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    private Integer sort;
}
