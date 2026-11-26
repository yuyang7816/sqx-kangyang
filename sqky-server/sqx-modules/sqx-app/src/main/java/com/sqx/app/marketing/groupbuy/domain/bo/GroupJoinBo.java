package com.sqx.app.marketing.groupbuy.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class GroupJoinBo {

    @Schema(description = "拼团活动ID")
    private Long groupId;

    @Schema(description = "收货地址ID（可选，缺省取默认地址）")
    private Long addressId;

    @Schema(description = "数量")
    private Integer quantity;
}
