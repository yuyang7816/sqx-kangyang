package com.sqx.app.health.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 家属绑定关系 */
@Data
@TableName("relative_binding")
@Schema(description = "家属绑定关系")
public class RelativeBinding implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "绑定编码（业务键）")
    @TableField("binding_code")
    private String bindingCode;

    @Schema(description = "申请人用户ID（查看方）")
    @TableField("applicant_user_id")
    private Long applicantUserId;

    @Schema(description = "被绑定用户ID（数据方）")
    @TableField("target_user_id")
    private Long targetUserId;

    @Schema(description = "关系称谓")
    private String relation;

    @Schema(description = "状态：0待确认 1已确认 2已拒绝 3已解绑")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
