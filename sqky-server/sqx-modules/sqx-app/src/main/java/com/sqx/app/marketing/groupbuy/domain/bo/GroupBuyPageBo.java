package com.sqx.app.marketing.groupbuy.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GroupBuyPageBo extends PageParam {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "状态")
    private Integer status;
}
