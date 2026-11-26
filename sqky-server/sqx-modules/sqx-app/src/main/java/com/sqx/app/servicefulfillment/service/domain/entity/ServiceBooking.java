package com.sqx.app.servicefulfillment.service.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 上门服务预约 */
@Data
@TableName("service_booking")
@Schema(description = "上门服务预约")
public class ServiceBooking implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "预约单号（业务键）")
    @TableField("booking_no")
    private String bookingNo;

    @Schema(description = "关联商城订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "用户姓名")
    @TableField("user_name")
    private String userName;

    @Schema(description = "用户手机号")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "服务项目ID")
    @TableField("service_id")
    private Long serviceId;

    @Schema(description = "服务编码")
    @TableField("service_code")
    private String serviceCode;

    @Schema(description = "服务名称")
    @TableField("service_name")
    private String serviceName;

    @Schema(description = "时段ID")
    @TableField("slot_id")
    private Long slotId;

    @Schema(description = "时段文案")
    @TableField("slot_label")
    private String slotLabel;

    @Schema(description = "预约日期")
    @TableField("book_date")
    private LocalDate bookDate;

    @Schema(description = "联系人")
    @TableField("contact_name")
    private String contactName;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "上门地址")
    @TableField("contact_address")
    private String contactAddress;

    @Schema(description = "状态：1待支付 2待派单 3已派单 5服务中 4已完成 0已取消")
    private Integer status;

    @Schema(description = "指派服务人员姓名")
    @TableField("staff_name")
    private String staffName;

    @Schema(description = "指派服务人员电话")
    @TableField("staff_phone")
    private String staffPhone;

    @Schema(description = "指派上门员用户ID")
    @TableField("staff_user_id")
    private Long staffUserId;

    @Schema(description = "派单时间")
    @TableField("dispatch_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dispatchTime;

    @Schema(description = "完成时间")
    @TableField("complete_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @Schema(description = "用户备注")
    private String remark;

    @Schema(description = "用户评分1-5")
    @TableField("review_score")
    private Integer reviewScore;

    @Schema(description = "评价内容")
    @TableField("review_content")
    private String reviewContent;

    @Schema(description = "评价时间")
    @TableField("review_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
