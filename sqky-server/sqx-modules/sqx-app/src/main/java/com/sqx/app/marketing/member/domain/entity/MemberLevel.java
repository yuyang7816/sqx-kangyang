package com.sqx.app.marketing.member.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 会员等级规则 */
@Data
@TableName("member_level")
@Schema(description = "会员等级规则")
public class MemberLevel implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "等级编码（业务键）")
    @TableField("level_code")
    private String levelCode;

    @Schema(description = "等级名称")
    @TableField("level_name")
    private String levelName;

    @Schema(description = "最低成长值（含）")
    @TableField("min_growth")
    private Integer minGrowth;

    @Schema(description = "最高成长值（含，NULL表示无上限）")
    @TableField("max_growth")
    private Integer maxGrowth;

    @Schema(description = "图标标识")
    private String icon;

    @Schema(description = "权益JSON数组")
    @TableField("benefits_json")
    private String benefitsJson;

    private Integer sort;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
