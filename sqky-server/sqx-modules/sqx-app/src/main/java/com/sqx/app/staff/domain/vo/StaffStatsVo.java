package com.sqx.app.staff.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 员工中心待办统计 */
@Data
public class StaffStatsVo {

    @Schema(description = "待处理报修")
    private Integer pendingRepair;

    @Schema(description = "处理中报修")
    private Integer processingRepair;

    @Schema(description = "上门待办（已派单/服务中）")
    private Integer serviceTodo;

    @Schema(description = "求职投递待处理")
    private Integer pendingJobApply;

    @Schema(description = "未结束社区活动数（已上架且未到结束）")
    private Integer openActivity;

    @Schema(description = "未结束志愿活动数（已上架且未到结束）")
    private Integer openVolunteer;

    @Schema(description = "本社区已发布资讯数")
    private Integer publishedNews;
}
