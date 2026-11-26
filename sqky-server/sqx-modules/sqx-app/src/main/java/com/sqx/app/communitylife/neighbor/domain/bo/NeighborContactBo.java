package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 联系发布者 */
@Data
public class NeighborContactBo {

    @NotBlank(message = "帖子编码不能为空")
    @Schema(description = "帖子编码")
    private String postCode;
}
