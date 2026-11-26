package com.sqx.app.homeaggregation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 首页 Banner 项（对齐 uniapp pages/index/index）
 */
@Data
public class HomeBannerVo {

    @Schema(description = "Banner ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图片地址")
    private String imageUrl;

    @Schema(description = "跳转类型：activity/news/product/page/url")
    private String jumpType;

    @Schema(description = "跳转目标ID")
    private Long jumpId;

    @Schema(description = "跳转外链或页面路径")
    private String jumpUrl;
}
