package com.sqx.app.servicefulfillment.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 服务 Tab 入口项（对齐 uniapp utils/serviceEntries.js） */
@Data
public class ServiceEntryVo {

    @Schema(description = "入口标识")
    private String id;

    @Schema(description = "入口名称")
    private String name;

    @Schema(description = "图标路径")
    private String icon;

    @Schema(description = "uniapp 页面路径")
    private String route;

    @Schema(description = "背景色")
    private String color;

    @Schema(description = "是否启用")
    private Boolean enabled;
}
