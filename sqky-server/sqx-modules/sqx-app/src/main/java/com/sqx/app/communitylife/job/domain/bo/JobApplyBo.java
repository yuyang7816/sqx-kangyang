package com.sqx.app.communitylife.job.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 岗位投递 */
@Data
public class JobApplyBo {

    @NotBlank(message = "岗位编码不能为空")
    @Schema(description = "岗位编码")
    private String jobCode;

    @Schema(description = "自我介绍/简历摘要")
    private String intro;
}
