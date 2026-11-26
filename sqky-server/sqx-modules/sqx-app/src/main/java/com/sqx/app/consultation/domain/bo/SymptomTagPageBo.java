package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 症状标签分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SymptomTagPageBo extends PageParam {

    @Schema(description = "标签编码")
    private String tagCode;

    @Schema(description = "症状名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
