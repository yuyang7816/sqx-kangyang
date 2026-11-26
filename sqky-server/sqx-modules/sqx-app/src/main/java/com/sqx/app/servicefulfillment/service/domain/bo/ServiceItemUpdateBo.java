package com.sqx.app.servicefulfillment.service.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端服务项目更新 BO */
@Data
public class ServiceItemUpdateBo extends ServiceItemSaveBo {

    @NotNull(message = "服务项目ID不能为空")
    private Long id;
}
