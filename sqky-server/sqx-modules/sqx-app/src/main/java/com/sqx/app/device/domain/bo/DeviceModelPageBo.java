package com.sqx.app.device.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 设备型号分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DeviceModelPageBo extends PageParam {

    @Schema(description = "型号编码")
    private String modelCode;

    @Schema(description = "型号名称")
    private String modelName;

    @Schema(description = "设备类型")
    private String deviceType;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
