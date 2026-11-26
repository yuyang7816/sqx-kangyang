package com.sqx.app.communitybase.favorite.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户收藏
 */
@Data
@TableName("user_favorite")
@Schema(description = "用户收藏")
public class UserFavorite implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "收藏类型")
    @TableField("target_type")
    private String targetType;

    @Schema(description = "收藏目标ID")
    @TableField("target_id")
    private Long targetId;

    @Schema(description = "收藏目标标题")
    @TableField("target_title")
    private String targetTitle;

    @Schema(description = "收藏目标图片")
    @TableField("target_image")
    private String targetImage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
