package com.sqx.app.communitylife.job.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 岗位 VO */
@Data
public class JobPostingVo {

    private Long id;

    @Schema(description = "岗位编码")
    private String jobCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "岗位分类")
    private String category;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "薪资描述")
    private String salary;

    @Schema(description = "薪资单位")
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
    private String contactPhone;

    @Schema(description = "投递人数")
    private Integer applyCount;

    @Schema(description = "招聘状态")
    private Integer status;

    @Schema(description = "是否已投递")
    private Boolean hasApplied;

    @Schema(description = "是否当前用户自己发布的岗位")
    private Boolean ownPost;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
