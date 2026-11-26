package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 推荐药品 */
@Data
public class DrugRecommendVo {

    @Schema(description = "药品ID")
    private Long id;

    @Schema(description = "药品编码")
    private String drugCode;

    @Schema(description = "药品名称")
    private String name;

    @Schema(description = "用法用量")
    private String usage;

    @Schema(description = "适应症")
    private String indication;

    @Schema(description = "注意事项")
    private String notes;
}
