package com.sqx.app.mallcommerce.domain.bo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 管理端订单详情查询 */
@Data
public class MallOrderInfoBo {

    @Schema(description = "订单号")
    private String orderNo;
}
