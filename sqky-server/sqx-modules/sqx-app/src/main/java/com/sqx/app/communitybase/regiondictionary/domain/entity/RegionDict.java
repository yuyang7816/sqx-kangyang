package com.sqx.app.communitybase.regiondictionary.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 省市区字典 */
@Data
@TableName("region_dict")
@Schema(description = "省市区字典")
public class RegionDict implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "区划编码")
    @TableField("region_code")
    private String regionCode;

    @Schema(description = "区划名称")
    @TableField("region_name")
    private String regionName;

    @Schema(description = "上级区划编码")
    @TableField("parent_code")
    private String parentCode;

    @Schema(description = "层级：1省 2市 3区县")
    private Integer level;

    @Schema(description = "排序")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
