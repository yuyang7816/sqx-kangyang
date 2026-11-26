package com.sqx.app.communitylife.neighbor.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 邻里信息帖子 */
@Data
@TableName("neighbor_post")
@Schema(description = "邻里信息帖子")
public class NeighborPost implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "帖子编码（业务键）")
    @TableField("post_code")
    private String postCode;

    @Schema(description = "发布用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "发布者姓名")
    @TableField("user_name")
    private String userName;

    @Schema(description = "发布者手机号")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "类型：idle闲置 help求助 share分享")
    @TableField("post_type")
    private String postType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "图片JSON数组")
    private String images;

    @Schema(description = "审核状态：0待审核 1已通过 2已驳回")
    @TableField("audit_status")
    private Integer auditStatus;

    @Schema(description = "审核备注")
    @TableField("audit_remark")
    private String auditRemark;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("audit_time")
    private LocalDateTime auditTime;

    @Schema(description = "浏览量")
    @TableField("view_count")
    private Integer viewCount;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
