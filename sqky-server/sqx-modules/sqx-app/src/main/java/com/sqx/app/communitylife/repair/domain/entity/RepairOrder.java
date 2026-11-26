package com.sqx.app.communitylife.repair.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 社区报修工单 */
@Data
@TableName("repair_order")
@Schema(description = "社区报修工单")
public class RepairOrder implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "报修单号（业务键）")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "报修用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "报修人姓名")
    @TableField("user_name")
    private String userName;

    @Schema(description = "报修人手机号")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "报修类型")
    @TableField("repair_type")
    private String repairType;

    @Schema(description = "报修位置")
    private String location;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "现场照片JSON数组")
    private String images;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "工单状态：1待处理 2处理中 3已完成")
    private Integer status;

    @Schema(description = "处理人姓名")
    @TableField("handler_name")
    private String handlerName;

    @Schema(description = "处理备注")
    @TableField("handle_remark")
    private String handleRemark;

    @Schema(description = "处理完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("handle_time")
    private LocalDateTime handleTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
