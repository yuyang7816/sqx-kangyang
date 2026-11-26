package com.sqx.app.device.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 设备绑定分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DeviceBindingPageBo extends PageParam {

    @Schema(description = "绑定编码")
    private String bindingCode;

    @Schema(description = "设备SN码")
    private String deviceSn;

    @Schema(description = "设备类型")
    private String deviceType;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "绑定状态：1有效 2已解绑")
    private Integer status;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
