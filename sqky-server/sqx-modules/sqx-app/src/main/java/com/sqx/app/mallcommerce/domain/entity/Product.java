package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城商品 SPU
 */
@Data
@TableName("product")
@Schema(description = "商城商品")
public class Product implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品编码（业务键）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "分类编码")
    @TableField("category_code")
    private String categoryCode;

    @Schema(description = "分类名称（冗余）")
    @TableField("category_name")
    private String categoryName;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "封面图")
    @TableField("cover_image")
    private String coverImage;

    @Schema(description = "轮播图JSON数组")
    private String images;

    @Schema(description = "展示价（最低SKU价）")
    private BigDecimal price;

    @Schema(description = "原价/划线价")
    @TableField("origin_price")
    private BigDecimal originPrice;

    @Schema(description = "已售数量")
    private Integer sold;

    @Schema(description = "总库存")
    private Integer stock;

    @Schema(description = "商品详情富文本")
    @TableField("detail_html")
    private String detailHtml;

    @Schema(description = "规格维度JSON")
    @TableField("spec_json")
    private String specJson;

    @Schema(description = "服务保障JSON数组，空则详情用全站标签库")
    private String assurances;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
