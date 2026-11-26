package com.sqx.app.communitybase.building.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 楼栋
 */
@Data
@TableName("building")
@Schema(description = "楼栋")
public class Building implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "楼栋编码")
    @TableField("building_code")
    private String buildingCode;

    @Schema(description = "楼栋名称")
    @TableField("building_name")
    private String buildingName;

    @Schema(description = "楼层数")
    @TableField("floor_count")
    private Integer floorCount;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
