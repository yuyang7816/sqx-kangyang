package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/** 食堂下单 BO */
@Data
public class CanteenOrderBo {

    @Schema(description = "用餐日期 yyyy-MM-dd")
    @NotBlank(message = "用餐日期不能为空")
    private String mealDate;

    @Schema(description = "餐次：breakfast/lunch/dinner")
    @NotBlank(message = "餐次不能为空")
    private String mealType;

    @Schema(description = "菜品明细")
    @NotEmpty(message = "请选择菜品")
    private List<DishLineBo> items;

    @Schema(description = "履约方式：仅支持 pickup 到店取餐（delivery 暂未开放）")
    private String fulfillType;

    @Schema(description = "送餐地址ID（暂未开放配送，可不传）")
    private Long addressId;

    @Schema(description = "备注")
    private String remark;

    @Data
    public static class DishLineBo {
        @Schema(description = "菜品ID")
        private Long dishId;
        @Schema(description = "数量")
        private Integer quantity;
        @Schema(description = "数量（uniapp qty）")
        private Integer qty;

        public Integer effectiveQty() {
            if (qty != null && qty > 0) {
                return qty;
            }
            return quantity == null || quantity < 1 ? 1 : quantity;
        }
    }
}
