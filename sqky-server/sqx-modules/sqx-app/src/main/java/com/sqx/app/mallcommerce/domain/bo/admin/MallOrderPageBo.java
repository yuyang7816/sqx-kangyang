package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端订单分页查询 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MallOrderPageBo extends PageParam {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "用户手机号")
    private String userPhone;
}
