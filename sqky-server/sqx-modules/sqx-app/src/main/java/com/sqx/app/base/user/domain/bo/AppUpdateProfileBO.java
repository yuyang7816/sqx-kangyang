package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 用户端修改个人资料（头像/名称/手机号/性别/年龄）
 */
@Data
public class AppUpdateProfileBO {

    @Schema(description = "昵称/用户名")
    @Size(max = 32, message = "名称最多32个字")
    private String userName;

    @Schema(description = "头像 URL（经 /file/upload 上传）")
    @Size(max = 500, message = "头像地址过长")
    private String avatar;

    @Schema(description = "手机号")
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "性别 1男 2女")
    @Min(value = 1, message = "性别取值无效")
    @Max(value = 2, message = "性别取值无效")
    private Integer sex;

    @Schema(description = "年龄")
    @Min(value = 1, message = "年龄取值无效")
    @Max(value = 150, message = "年龄取值无效")
    private Integer age;
}
