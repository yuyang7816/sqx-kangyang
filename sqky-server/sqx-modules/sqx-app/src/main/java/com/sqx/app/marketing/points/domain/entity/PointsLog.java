package com.sqx.app.marketing.points.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 积分变动流水 */
@Data
@TableName("points_log")
@Schema(description = "积分变动流水")
public class PointsLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "变动积分（正数获得，负数消耗）")
    @TableField("change_points")
    private Integer changePoints;

    @Schema(description = "变动后余额")
    @TableField("balance_after")
    private Integer balanceAfter;

    @Schema(description = "方向：1获得 2消耗")
    private Integer direction;

    @Schema(description = "来源类型")
    @TableField("source_type")
    private String sourceType;

    @Schema(description = "来源业务ID")
    @TableField("source_id")
    private String sourceId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
