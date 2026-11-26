package com.sqx.app.communitylife.job.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 灵活就业岗位 */
@Data
@TableName("job_posting")
@Schema(description = "灵活就业岗位")
public class JobPosting implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "岗位编码（业务键）")
    @TableField("job_code")
    private String jobCode;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    @TableField("publisher_user_id")
    private Long publisherUserId;

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "岗位分类")
    private String category;

    @Schema(description = "公司名称")
    @TableField("company_name")
    private String companyName;

    @Schema(description = "薪资描述")
    private String salary;

    @Schema(description = "薪资单位")
    @TableField("salary_unit")
    private String salaryUnit;

    @Schema(description = "工作地点")
    private String location;

    @Schema(description = "岗位简介")
    private String description;

    @Schema(description = "岗位详情")
    private String content;

    @Schema(description = "任职要求")
    private String requirements;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "投递人数")
    @TableField("apply_count")
    private Integer applyCount;

    @Schema(description = "招聘状态：1招聘中 2已暂停 3已结束")
    private Integer status;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
