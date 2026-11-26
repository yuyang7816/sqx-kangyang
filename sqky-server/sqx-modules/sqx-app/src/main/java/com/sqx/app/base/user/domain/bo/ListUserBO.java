package com.sqx.app.base.user.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author chengming
 * @since 2025/4/24
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ListUserBO extends PageParam {

    @Schema(description = "手机号（模糊搜索）")
    private String phone;

    @Schema(description = "用户名（模糊搜索）")
    private String username;

    @Schema(description = "状态 1正常 2禁用")
    private Integer status;

    @Schema(description = "用户类型 0未认证 1普通用户 2企业用户")
    private Integer userType;

    @Schema(description = "实名状态：0未认证 1待审核 2已通过 3已驳回")
    private Integer realnameStatus;

    @Schema(description = "居民生活社区ID")
    private Long communityId;

    @Schema(description = "员工工作社区ID")
    private Long staffCommunityId;

    @Schema(description = "是否上门员/员工：0否 1是")
    private Integer isServiceStaff;
}
