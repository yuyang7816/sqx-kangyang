package com.sqx.app.marketing.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/** 会员权益 VO */
@Data
public class MemberBenefitsVo {

    @Schema(description = "当前等级名称")
    private String levelName;

    @Schema(description = "成长值")
    private Integer growth;

    @Schema(description = "等级列表")
    private List<LevelItemVo> levels;

    @Schema(description = "当前等级权益")
    private List<Map<String, Object>> benefits;

    @Schema(description = "成长值获取途径")
    private List<GrowthWayVo> obtainWays;

    @Data
    public static class LevelItemVo {
        private String name;
        private String range;
        private String icon;
        private Integer threshold;
    }
}
