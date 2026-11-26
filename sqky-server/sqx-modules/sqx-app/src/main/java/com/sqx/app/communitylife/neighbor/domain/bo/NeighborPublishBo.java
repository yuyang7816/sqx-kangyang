package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;

/** 邻里信息发布 */
@Data
public class NeighborPublishBo {

    @NotBlank(message = "类型不能为空")
    @Schema(description = "类型：idle/help/share")
    private String postType;

    @NotBlank(message = "标题不能为空")
    @Schema(description = "标题")
    private String title;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "价格（闲置转让）")
    private BigDecimal price;

    @Schema(description = "图片列表")
    private List<String> images;
}
