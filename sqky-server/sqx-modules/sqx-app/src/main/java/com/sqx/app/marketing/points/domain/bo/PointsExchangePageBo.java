package com.sqx.app.marketing.points.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PointsExchangePageBo extends PageParam {
    private String exchangeNo;
    private String userPhone;
    private String status;
}
