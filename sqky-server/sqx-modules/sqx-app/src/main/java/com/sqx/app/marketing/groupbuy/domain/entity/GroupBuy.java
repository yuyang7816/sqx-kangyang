package com.sqx.app.marketing.groupbuy.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 拼团/秒杀活动 */
@Data
@TableName("group_buy")
@Schema(description = "拼团/秒杀活动")
public class GroupBuy implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "活动编码（业务键）")
    @TableField("activity_code")
    private String activityCode;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "类型：group拼团 seckill秒杀")
    private String type;

    @Schema(description = "关联商品ID")
    @TableField("product_id")
    private Long productId;

    @Schema(description = "商品编码（冗余）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "商品名称（冗余）")
    @TableField("product_name")
    private String productName;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "原价/划线价")
    @TableField("original_price")
    private BigDecimal originalPrice;

    @Schema(description = "拼团价")
    @TableField("group_price")
    private BigDecimal groupPrice;

    @Schema(description = "秒杀价")
    @TableField("seckill_price")
    private BigDecimal seckillPrice;

    @Schema(description = "成团人数")
    @TableField("group_size")
    private Integer groupSize;

    @Schema(description = "秒杀总量")
    @TableField("seckill_total")
    private Integer seckillTotal;

    @Schema(description = "秒杀已售")
    @TableField("seckill_sold")
    private Integer seckillSold;

    @Schema(description = "已拼/已售数量")
    private Integer sold;

    @Schema(description = "状态：1进行中 2已结束")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("start_time")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("end_time")
    private LocalDateTime endTime;

    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
