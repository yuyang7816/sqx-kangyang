package com.sqx.app.health.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 健康档案分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HealthProfilePageBo extends PageParam {

    @Schema(description = "档案编码")
    private String profileCode;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
