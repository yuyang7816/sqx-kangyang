package com.sqx.app.communitylife.neighbor.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 邻里联系 VO */
@Data
public class NeighborContactVo {

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "发布者用户ID")
    private Long publisherUserId;

    @Schema(description = "发布者姓名")
    private String publisherName;

    @Schema(description = "发布者手机号（脱敏）")
    private String publisherPhone;

    @Schema(description = "帖子标题")
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
