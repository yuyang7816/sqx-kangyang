package com.sqx.app.servicefulfillment.service.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端服务项目详情/删除 BO */
@Data
public class ServiceItemInfoBo {

    @NotNull(message = "服务项目ID不能为空")
    private Long id;
}
