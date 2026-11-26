package com.sqx.app.communitylife.neighbor.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 邻里信息 VO */
@Data
public class NeighborPostVo {

    private Long id;

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布者姓名")
    private String userName;

    @Schema(description = "类型")
    private String postType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "图片列表")
    private List<String> images;

    @Schema(description = "审核状态")
    private Integer auditStatus;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "发布者用户ID")
    private Long userId;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @com.fasterxml.jackson.annotation.JsonProperty("isOwner")
    @Schema(description = "是否本人发布")
    private Boolean isOwner;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
