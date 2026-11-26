package com.sqx.app.communitybase.address.domain.vo;

import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AddressVo extends UserAddress {

    @Schema(description = "社区名称")
    private String communityName;
}
