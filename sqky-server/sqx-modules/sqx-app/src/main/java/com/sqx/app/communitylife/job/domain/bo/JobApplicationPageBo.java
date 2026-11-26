package com.sqx.app.communitylife.job.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 投递记录分页（管理端） */
@EqualsAndHashCode(callSuper = true)
@Data
public class JobApplicationPageBo extends PageParam {

    @Schema(description = "岗位编码")
    private String jobCode;

    @Schema(description = "岗位名称")
    private String jobTitle;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "投递状态")
    private Integer status;
}
