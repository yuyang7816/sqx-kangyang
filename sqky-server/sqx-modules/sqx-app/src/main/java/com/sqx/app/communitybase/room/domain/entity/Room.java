package com.sqx.app.communitybase.room.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 房间
 */
@Data
@TableName("room")
@Schema(description = "房间")
public class Room implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属楼栋ID")
    @TableField("building_id")
    private Long buildingId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "房间号")
    @TableField("room_no")
    private String roomNo;

    @Schema(description = "楼层")
    @TableField("floor_no")
    private Integer floorNo;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
