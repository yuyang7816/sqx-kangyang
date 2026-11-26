package com.sqx.app.health.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 家属绑定分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RelativeBindingPageBo extends PageParam {

    @Schema(description = "绑定编码")
    private String bindingCode;

    @Schema(description = "申请人手机号")
    private String applicantPhone;

    @Schema(description = "被绑定人手机号")
    private String targetPhone;

    @Schema(description = "状态：0待确认 1已确认 2已拒绝 3已解绑")
    private Integer status;
}
