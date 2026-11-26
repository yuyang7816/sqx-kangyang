package com.sqx.app.marketing.points.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端-积分流水分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PointsLogPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "方向：1获得 2消耗")
    private Integer direction;

    @Schema(description = "来源类型")
    private String sourceType;
}
