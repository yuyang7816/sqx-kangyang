package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单物流
 */
@Data
@TableName("logistics")
@Schema(description = "订单物流")
public class Logistics implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "订单号（业务键）")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "物流公司")
    private String company;

    @Schema(description = "物流单号")
    @TableField("tracking_no")
    private String trackingNo;

    @Schema(description = "物流状态文案")
    @TableField("status_name")
    private String statusName;

    @Schema(description = "最新轨迹描述")
    @TableField("latest_desc")
    private String latestDesc;

    @Schema(description = "最新轨迹时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("latest_time")
    private LocalDateTime latestTime;

    @Schema(description = "轨迹JSON数组")
    @TableField("timeline_json")
    private String timelineJson;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
