package com.sqx.app.communitybase.regiondictionary.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 字典枚举项（code + 展示名）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "字典枚举项")
public class DictItemVo {

    @Schema(description = "业务编码")
    private String code;

    @Schema(description = "展示名称")
    private String label;
}
