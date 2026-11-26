package com.sqx.app.servicefulfillment.service.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 上门服务预约 BO */
@Data
public class ServiceBookBo {

    @NotNull(message = "服务项目不能为空")
    @Schema(description = "服务项目ID")
    private Long serviceId;

    @NotNull(message = "时段不能为空")
    @Schema(description = "时段ID")
    private Long slotId;

    @NotBlank(message = "预约日期不能为空")
    @Schema(description = "预约日期 yyyy-MM-dd")
    private String bookDate;

    @Schema(description = "上门地址ID")
    private Long addressId;

    @Schema(description = "备注")
    private String remark;
}
