package com.sqx.app.marketing.member.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MemberLevelPageBo extends PageParam {
    private String levelCode;
    private String levelName;
    private Integer status;
}
