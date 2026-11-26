package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/** 家属健康详情出参 */
@Data
public class RelativeHealthVo {

    @Schema(description = "亲属档案信息")
    private Map<String, Object> profile;

    @Schema(description = "实时指标")
    private Map<String, Object> realtime;

    @Schema(description = "近7日趋势")
    private List<Map<String, Object>> trend7;

    @Schema(description = "更新时间")
    private String updatedAt;
}
