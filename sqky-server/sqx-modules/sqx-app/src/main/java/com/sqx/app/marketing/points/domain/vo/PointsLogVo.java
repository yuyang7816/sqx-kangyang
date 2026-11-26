package com.sqx.app.marketing.points.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 积分流水 VO */
@Data
public class PointsLogVo {

    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "变动积分（正数获得，负数消耗）")
    private Integer changePoints;

    @Schema(description = "变动后余额")
    private Integer balanceAfter;

    @Schema(description = "方向：1获得 2消耗")
    private Integer direction;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源业务ID")
    private String sourceId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
