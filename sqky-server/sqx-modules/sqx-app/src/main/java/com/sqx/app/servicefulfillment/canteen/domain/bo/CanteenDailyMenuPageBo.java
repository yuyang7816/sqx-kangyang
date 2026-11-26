package com.sqx.app.servicefulfillment.canteen.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端每日排菜分页 BO */
@EqualsAndHashCode(callSuper = true)
@Data
public class CanteenDailyMenuPageBo extends PageParam {

    @Schema(description = "供应日期 yyyy-MM-dd")
    private String menuDate;

    @Schema(description = "餐次")
    private String mealType;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
