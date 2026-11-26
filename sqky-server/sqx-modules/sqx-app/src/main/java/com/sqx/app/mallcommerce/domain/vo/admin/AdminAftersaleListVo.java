package com.sqx.app.mallcommerce.domain.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 管理端售后列表 VO */
@Data
public class AdminAftersaleListVo {

    private Long id;
    private String aftersaleNo;
    private String orderNo;
    private String userPhone;
    private String aftersaleType;
    private String reason;
    private String status;
    private String statusName;
    private String auditRemark;
    /** 退货物流单号 */
    private String returnTrackingNo;
    /** 售后类型文案 */
    private String aftersaleTypeName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
