package com.sqx.app.help.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HelpArticleVo {

    private Long id;
    private String articleCode;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String content;
    private Integer isHot;
    private Integer views;
    private Integer sort;
    private Integer status;

    @Schema(description = "更新时间（移动端展示）")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime updatedAt;
}
