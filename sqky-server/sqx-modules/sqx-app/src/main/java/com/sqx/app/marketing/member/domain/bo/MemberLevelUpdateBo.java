package com.sqx.app.marketing.member.domain.bo;

import lombok.Data;

@Data
public class MemberLevelUpdateBo {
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
