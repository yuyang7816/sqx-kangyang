package com.sqx.app.health.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 健康数据记录分页查询（管理端） */
@EqualsAndHashCode(callSuper = true)
@Data
public class HealthRecordPageBo extends PageParam {

    @Schema(description = "记录编码")
    private String recordCode;

    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "来源：manual/device")
    private String source;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
