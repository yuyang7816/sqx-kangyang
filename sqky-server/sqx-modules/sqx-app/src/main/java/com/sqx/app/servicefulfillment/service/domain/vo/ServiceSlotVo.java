package com.sqx.app.servicefulfillment.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 移动端服务时段 VO */
@Data
public class ServiceSlotVo {

    @Schema(description = "时段ID")
    private Long id;

    @Schema(description = "时段文案")
    private String time;

    @Schema(description = "是否已满")
    private Boolean full;
}
