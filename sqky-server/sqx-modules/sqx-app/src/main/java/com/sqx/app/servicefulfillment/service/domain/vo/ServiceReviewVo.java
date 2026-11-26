package com.sqx.app.servicefulfillment.service.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceReviewVo {

    @Schema(description = "订单号")
    private String orderId;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "评分")
    private Integer score;

    @Schema(description = "评价内容")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    @Schema(description = "服务人员")
    private String staffName;
}
