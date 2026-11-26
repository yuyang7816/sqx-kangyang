package com.sqx.app.news.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("news_article")
@Schema(description = "健康资讯文章")
public class NewsArticle implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("article_code")
    private String articleCode;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    @TableField("publisher_user_id")
    private Long publisherUserId;

    @TableField("category_id")
    private Long categoryId;

    @TableField("category_name")
    private String categoryName;

    private String title;
    private String summary;
    private String cover;
    private String content;
    private Integer views;

    @TableField("publish_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate;

    private Integer status;

    @Schema(description = "是否推荐：0否 1是")
    @TableField("is_recommend")
    private Integer isRecommend;

    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
