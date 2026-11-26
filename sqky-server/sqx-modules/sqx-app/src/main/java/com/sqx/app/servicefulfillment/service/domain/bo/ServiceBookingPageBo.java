package com.sqx.app.servicefulfillment.service.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端预约单分页 BO */
@EqualsAndHashCode(callSuper = true)
@Data
public class ServiceBookingPageBo extends PageParam {

    private String bookingNo;
    private String orderNo;
    private String serviceName;
    private String bookDate;
    private Integer status;
    private Long communityId;
}
