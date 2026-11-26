package com.sqx.app.communitybase.address.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class AddressEditBo extends AddressSaveBo {

    @Schema(description = "地址ID")
    @NotNull(message = "地址ID不能为空")
    private Long id;
}
