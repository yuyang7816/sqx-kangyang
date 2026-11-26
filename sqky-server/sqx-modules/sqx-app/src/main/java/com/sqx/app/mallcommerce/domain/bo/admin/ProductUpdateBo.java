package com.sqx.app.mallcommerce.domain.bo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端更新商品 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductUpdateBo extends ProductSaveBo {

    @Schema(description = "商品ID")
    private Long id;
}
