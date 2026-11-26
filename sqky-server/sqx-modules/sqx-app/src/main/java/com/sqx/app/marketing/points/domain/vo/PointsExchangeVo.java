package com.sqx.app.marketing.points.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 积分兑换单 VO */
@Data
public class PointsExchangeVo {

    @Schema(description = "兑换单ID")
    private Long id;

    @Schema(description = "兑换单号")
    private String exchangeNo;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String productImage;

    @Schema(description = "消耗积分")
    private Integer points;

    @Schema(description = "自提核销码")
    private String pickupCode;

    @Schema(description = "状态：pending/done/expired")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "兑换时间")
    private LocalDateTime createTime;

    @Schema(description = "用户手机")
    private String userPhone;
}
