package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 家属列表项 */
@Data
public class RelativeVo {

    @Schema(description = "绑定请求ID（确认/拒绝时使用）")
    private Long requestId;

    @Schema(description = "对方用户ID（发起方列表=被绑定人；待确认列表=申请人）")
    private Long userId;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "关系称谓")
    private String relation;

    @Schema(description = "绑定状态：0待确认 1已确认")
    private Integer status;

    @Schema(description = "绑定编码")
    private String bindingCode;
}
