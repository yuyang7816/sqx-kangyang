package com.sqx.app.communitybase.community.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 社区 Tab 功能入口 */
@Data
public class CommunityFuncMenuVo {

    @Schema(description = "入口标识")
    private String key;

    @Schema(description = "入口名称")
    private String name;

    @Schema(description = "图标路径")
    private String icon;

    @Schema(description = "背景色")
    private String bgColor;

    @Schema(description = "uniapp 页面路径")
    private String url;
}
