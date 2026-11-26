package com.sqx.app.marketing.points.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PointsProductPageBo extends PageParam {
    private String productCode;
    private String name;
    private String categoryCode;
    private Integer status;
}
