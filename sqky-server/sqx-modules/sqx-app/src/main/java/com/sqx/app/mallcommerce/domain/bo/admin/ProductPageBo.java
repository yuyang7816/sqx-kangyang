package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端商品分页查询 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductPageBo extends PageParam {

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "上架状态")
    private Integer status;
}
