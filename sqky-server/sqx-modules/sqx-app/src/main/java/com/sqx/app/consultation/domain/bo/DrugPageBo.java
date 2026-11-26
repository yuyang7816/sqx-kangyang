package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 药品分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DrugPageBo extends PageParam {

    @Schema(description = "药品编码")
    private String drugCode;

    @Schema(description = "药品名称")
    private String name;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
