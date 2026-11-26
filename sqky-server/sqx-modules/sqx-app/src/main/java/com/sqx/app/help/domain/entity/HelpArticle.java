package com.sqx.app.help.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("help_article")
@Schema(description = "帮助文章")
public class HelpArticle implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("article_code")
    private String articleCode;

    @TableField("category_id")
    private Long categoryId;

    @TableField("category_name")
    private String categoryName;

    private String title;
    private String content;

    @TableField("is_hot")
    private Integer isHot;

    private Integer views;
    private Integer sort;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
