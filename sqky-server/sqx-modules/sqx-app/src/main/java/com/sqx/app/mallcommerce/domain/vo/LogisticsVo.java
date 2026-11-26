package com.sqx.app.mallcommerce.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流 VO
 */
@Data
public class LogisticsVo {

    @Schema(description = "物流状态文案")
    private String statusName;

    @Schema(description = "最新轨迹描述")
    private String latestDesc;

    @Schema(description = "物流公司")
    private String company;

    @Schema(description = "物流单号")
    private String trackingNo;

    @Schema(description = "轨迹时间线")
    private List<TimelineItemVo> timeline;

    @Data
    public static class TimelineItemVo {

        @Schema(description = "轨迹描述")
        private String desc;

        @Schema(description = "轨迹时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime time;
    }
}
