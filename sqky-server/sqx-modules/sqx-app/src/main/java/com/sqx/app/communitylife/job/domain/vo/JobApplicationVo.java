package com.sqx.app.communitylife.job.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 投递记录 VO（管理端） */
@Data
public class JobApplicationVo {

    private Long id;

    @Schema(description = "岗位编码")
    private String jobCode;

    @Schema(description = "岗位名称")
    private String jobTitle;

    @Schema(description = "薪资文案")
    private String salaryText;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "自我介绍")
    private String intro;

    @Schema(description = "投递状态")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;
}
