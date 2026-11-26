package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 药品 */
@Data
@TableName("drug")
@Schema(description = "药品")
public class Drug implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "药品编码（业务键）")
    @TableField("drug_code")
    private String drugCode;

    @Schema(description = "药品名称")
    private String name;

    @Schema(description = "用法用量")
    @TableField("`usage`")
    private String usage;

    @Schema(description = "适应症")
    private String indication;

    @Schema(description = "注意事项")
    private String notes;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
