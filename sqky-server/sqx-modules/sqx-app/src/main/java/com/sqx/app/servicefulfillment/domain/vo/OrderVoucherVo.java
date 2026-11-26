package com.sqx.app.servicefulfillment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 订单凭证/核销码 VO（食堂订餐等） */
@Data
public class OrderVoucherVo {

    @Schema(description = "凭证类型名称")
    private String typeName;

    @Schema(description = "商品/服务名称")
    private String productName;

    @Schema(description = "凭证号/核销码")
    private String voucherNo;

    @Schema(description = "有效期至")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validUntil;

    @Schema(description = "二维码图片URL（可选）")
    private String qrCode;
}
