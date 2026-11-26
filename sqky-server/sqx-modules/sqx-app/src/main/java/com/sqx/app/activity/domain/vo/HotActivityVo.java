package com.sqx.app.activity.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页热门活动 VO（字符串 status 对齐 uniapp 首页）
 */
@Data
public class HotActivityVo {

    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "状态：registering/full/ended")
    private String status;

    @Schema(description = "已报名人数")
    private Integer count;
}
