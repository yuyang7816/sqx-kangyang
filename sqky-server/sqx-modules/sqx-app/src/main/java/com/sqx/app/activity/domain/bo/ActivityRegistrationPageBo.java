package com.sqx.app.activity.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报名名单分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityRegistrationPageBo extends PageParam {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String activityTitle;

    @Schema(description = "用户手机号")
    private String userPhone;
}
