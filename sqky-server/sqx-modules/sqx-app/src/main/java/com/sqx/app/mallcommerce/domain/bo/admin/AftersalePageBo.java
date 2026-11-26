package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端售后分页查询 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AftersalePageBo extends PageParam {

    @Schema(description = "售后单号")
    private String aftersaleNo;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "售后状态")
    private String status;

    @Schema(description = "用户手机号")
    private String userPhone;
}
