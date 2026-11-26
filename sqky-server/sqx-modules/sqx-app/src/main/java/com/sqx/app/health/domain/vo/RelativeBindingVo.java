package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 家属绑定管理出参 */
@Data
public class RelativeBindingVo {

    private Long id;
    private String bindingCode;
    private Long applicantUserId;
    private String applicantPhone;
    private String applicantName;
    private Long targetUserId;
    private String targetPhone;
    private String targetName;
    private String relation;
    private Integer status;
    private String createTime;
}
