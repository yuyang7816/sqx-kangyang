package com.sqx.app.marketing.groupbuy.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 拼团成员 */
@Data
@TableName("group_member")
@Schema(description = "拼团成员")
public class GroupMember implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "拼团活动ID")
    @TableField("group_buy_id")
    private Long groupBuyId;

    @Schema(description = "活动编码（冗余）")
    @TableField("activity_code")
    private String activityCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "用户昵称（冗余）")
    @TableField("user_name")
    private String userName;

    @Schema(description = "用户头像（冗余）")
    private String avatar;

    @Schema(description = "关联订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "关联订单ID")
    @TableField("mall_order_id")
    private Long mallOrderId;

    @Schema(description = "是否团长：0否 1是")
    @TableField("is_leader")
    private Integer isLeader;

    @Schema(description = "状态：0待支付 1已参团 2已成团")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("join_time")
    private LocalDateTime joinTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
