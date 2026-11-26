package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 管理端按手机号 + 社区添加/升级为员工（上门员）
 */
@Data
public class UpsertStaffBO {

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "员工工作社区ID（与居民社区分离，仅管理端设置）")
    @NotNull(message = "工作社区不能为空")
    private Long staffCommunityId;

    @Schema(description = "用户名，可选；默认用手机号")
    private String userName;
}
