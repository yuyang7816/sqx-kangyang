package com.sqx.app.communitylife.repair.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 报修工单 VO */
@Data
public class RepairOrderVo {

    @Schema(description = "报修单号")
    private String orderNo;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "报修人姓名")
    private String userName;

    @Schema(description = "报修人头像")
    private String userAvatar;

    @Schema(description = "报修人手机号")
    private String userPhone;

    @Schema(description = "报修类型")
    private String repairType;

    @Schema(description = "报修位置")
    private String location;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "现场照片")
    private List<String> images;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "工单状态：1待处理 2处理中 3已完成")
    private Integer status;

    @Schema(description = "状态文案")
    private String statusLabel;

    @Schema(description = "处理人姓名")
    private String handlerName;

    @Schema(description = "处理备注")
    private String handleRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
