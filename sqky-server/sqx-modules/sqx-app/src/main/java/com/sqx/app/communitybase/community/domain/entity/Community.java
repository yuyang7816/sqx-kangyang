package com.sqx.app.communitybase.community.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 社区
 */
@Data
@TableName("community")
@Schema(description = "社区")
public class Community implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "社区编码")
    @TableField("community_code")
    private String communityCode;

    @Schema(description = "社区名称")
    @TableField("community_name")
    private String communityName;

    @Schema(description = "社区 Logo（经 /file/upload）")
    private String logo;

    @Schema(description = "社区地址")
    private String address;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "食堂送餐上门运费（元/单）")
    @TableField("canteen_delivery_fee")
    private BigDecimal canteenDeliveryFee;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
