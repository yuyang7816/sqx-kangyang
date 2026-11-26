package com.sqx.app.servicefulfillment.canteen.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端菜品分页 BO */
@EqualsAndHashCode(callSuper = true)
@Data
public class CanteenDishPageBo extends PageParam {

    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "餐次")
    private String mealType;

    @Schema(description = "上架状态")
    private Integer status;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
