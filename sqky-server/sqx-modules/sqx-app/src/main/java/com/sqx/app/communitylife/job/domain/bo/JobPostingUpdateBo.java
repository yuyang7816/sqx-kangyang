package com.sqx.app.communitylife.job.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/** 岗位更新 */
@EqualsAndHashCode(callSuper = true)
@Data
public class JobPostingUpdateBo extends JobPostingSaveBo {

    @NotNull(message = "岗位ID不能为空")
    @Schema(description = "岗位ID")
    private Long id;

    @Schema(description = "招聘状态：1招聘中 2已暂停 3已结束")
    private Integer status;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;
}
