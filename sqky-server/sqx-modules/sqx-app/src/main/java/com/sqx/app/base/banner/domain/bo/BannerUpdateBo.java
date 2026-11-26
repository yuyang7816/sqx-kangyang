package com.sqx.app.base.banner.domain.bo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotNull;

/**
 * @author sqx
 * @since 2025-05-16 13:49:04
 */
@Data
public class BannerUpdateBo {

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图片地址")
    private String imageUrl;

    @Schema(description = "分类1banner图 2金刚区分类")
    private Integer classify;

    @Schema(description = "跳转地址 ")
    private String url;

    @Schema(description = "跳转类型：1外链 2活动 3商品 4页面 5资讯")
    private Integer jumpType;

    @Schema(description = "跳转目标业务ID")
    private Long jumpId;

    @Schema(description = "是否快捷入口：0否 1是")
    private Integer quickEntry;

    @Schema(description = "顺序")
    private Integer sort;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "状态：1启用 2隐藏")
    private Integer state;
}
