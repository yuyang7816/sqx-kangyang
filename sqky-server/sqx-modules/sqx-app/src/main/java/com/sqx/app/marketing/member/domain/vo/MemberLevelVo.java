package com.sqx.app.marketing.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 会员等级 Admin VO */
@Data
public class MemberLevelVo {

    private Long id;
    private String levelCode;
    private String levelName;
    private Integer minGrowth;
    private Integer maxGrowth;
    private String icon;
    private String benefitsJson;
    private Integer sort;
    private Integer status;
}
