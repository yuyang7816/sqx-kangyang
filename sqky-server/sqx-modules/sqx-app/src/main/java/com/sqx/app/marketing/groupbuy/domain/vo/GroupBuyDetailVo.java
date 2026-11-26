package com.sqx.app.marketing.groupbuy.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 拼团详情 VO */
@Data
public class GroupBuyDetailVo {

    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "类型：group/seckill")
    private String type;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "关联商品ID")
    private Long productId;

    @Schema(description = "原价")
    private BigDecimal originalPrice;

    @Schema(description = "拼团价")
    private BigDecimal groupPrice;

    @Schema(description = "秒杀价")
    private BigDecimal seckillPrice;

    @Schema(description = "成团人数")
    private Integer groupSize;

    @Schema(description = "已拼/已售")
    private Integer sold;

    @Schema(description = "当前团成员")
    private List<GroupMemberVo> members;

    @Schema(description = "当前用户是否已参团")
    private Boolean hasJoined;

    @Schema(description = "活动结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
