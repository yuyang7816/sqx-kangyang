package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/** 医生（管理端） */
@Data
public class DoctorAdminVo {

    private Long id;
    private String doctorCode;
    private Long communityId;
    private String name;
    private String title;
    private String dept;
    private String specialty;
    private String avatar;
    private Long userId;
    /** 绑定 App 用户展示名 */
    private String boundUserName;
    /** 绑定 App 用户手机号 */
    private String boundUserPhone;
    /** 挂号费；null=跟随全局 */
    private java.math.BigDecimal consultFee;
    /** 医生实得比例；null=跟随全局 */
    private java.math.BigDecimal commissionRate;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
