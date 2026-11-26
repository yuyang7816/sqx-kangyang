package com.sqx.app.homeaggregation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 金刚区快捷入口
 */
@Data
public class HomeQuickEntryVo {

    @Schema(description = "入口ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图标")
    private String imageUrl;

    @Schema(description = "跳转类型")
    private String jumpType;

    @Schema(description = "跳转目标ID")
    private Long jumpId;

    @Schema(description = "跳转路径")
    private String jumpUrl;
}
