package com.sqx.app.mallcommerce.domain.bo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 管理端商品详情 */
@Data
public class ProductInfoBo {

    @Schema(description = "商品ID")
    private Long id;
}
