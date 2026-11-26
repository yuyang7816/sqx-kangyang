package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 症状标签 */
@Data
@TableName("symptom_tag")
@Schema(description = "症状标签")
public class SymptomTag implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "标签编码（业务键）")
    @TableField("tag_code")
    private String tagCode;

    @Schema(description = "症状名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "排序")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
