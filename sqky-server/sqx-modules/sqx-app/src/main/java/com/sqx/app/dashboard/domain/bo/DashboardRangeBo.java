package com.sqx.app.dashboard.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端数据统计统一时间筛选
 * rangeType: today / yesterday / last7days / month / year / custom
 */
@Data
@Schema(description = "数据统计时间范围入参")
public class DashboardRangeBo {

    @Schema(description = "快捷范围：today/yesterday/last7days/month/year/custom，默认 last7days")
    private String rangeType;

    @Schema(description = "自定义开始时间（rangeType=custom 时必填）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "自定义结束时间（rangeType=custom 时必填，含当天）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
