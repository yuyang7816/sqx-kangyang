package com.sqx.app.activity.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 更新活动
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityUpdateBo extends ActivitySaveBo {

    @Schema(description = "活动ID")
    @NotNull(message = "活动ID不能为空")
    private Long id;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;
}
