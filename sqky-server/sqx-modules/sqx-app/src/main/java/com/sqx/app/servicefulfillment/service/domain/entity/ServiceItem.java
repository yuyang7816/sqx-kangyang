package com.sqx.app.servicefulfillment.service.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 上门服务项目 */
@Data
@TableName("service_item")
@Schema(description = "上门服务项目")
public class ServiceItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "服务编码（业务键）")
    @TableField("service_code")
    private String serviceCode;

    @Schema(description = "服务名称")
    private String name;

    @Schema(description = "图标URL")
    private String icon;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "计费单位：h/次")
    private String unit;

    @Schema(description = "默认服务时长（小时）")
    @TableField("duration_hours")
    private Integer durationHours;

    @Schema(description = "服务说明")
    private String description;

    @Schema(description = "上架状态：1上架 0下架")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
