package com.sqx.app.marketing.points.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 积分兑换商品 */
@Data
@TableName("points_product")
@Schema(description = "积分兑换商品")
public class PointsProduct implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品编码（业务键）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类编码")
    @TableField("category_code")
    private String categoryCode;

    @Schema(description = "分类名称（冗余）")
    @TableField("category_name")
    private String categoryName;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "兑换所需积分")
    @TableField("points_cost")
    private Integer pointsCost;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "累计兑换数")
    @TableField("exchange_count")
    private Integer exchangeCount;

    @Schema(description = "商品详情")
    @TableField("detail_html")
    private String detailHtml;

    @Schema(description = "状态：1上架 2下架")
    private Integer status;

    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
