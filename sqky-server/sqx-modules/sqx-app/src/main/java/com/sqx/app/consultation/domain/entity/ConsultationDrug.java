package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/** 问诊推荐药品关联 */
@Data
@TableName("consultation_drug")
@Schema(description = "问诊推荐药品")
public class ConsultationDrug implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "问诊ID")
    @TableField("consult_id")
    private Long consultId;

    @Schema(description = "药品ID")
    @TableField("drug_id")
    private Long drugId;

    @Schema(description = "推荐用法")
    @TableField("`usage`")
    private String usage;

    @Schema(description = "排序")
    @TableField("sort_order")
    private Integer sortOrder;
}
