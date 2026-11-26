package com.sqx.app.communitylife.job.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/** 岗位保存 */
@Data
public class JobPostingSaveBo {

    @Schema(description = "岗位编码，新增可空")
    private String jobCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;

    @NotBlank(message = "岗位名称不能为空")
    @Schema(description = "岗位名称")
    private String title;

    @NotBlank(message = "岗位分类不能为空")
    @Schema(description = "岗位分类")
    private String category;

    @NotBlank(message = "公司名称不能为空")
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

    @Schema(description = "排序")
    private Integer sort;
}
