package com.sqx.app.servicefulfillment.service.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端服务项目分页 BO */
@EqualsAndHashCode(callSuper = true)
@Data
public class ServiceItemPageBo extends PageParam {

    private String name;
    private String serviceCode;
    private Integer status;
    private Long communityId;
}
