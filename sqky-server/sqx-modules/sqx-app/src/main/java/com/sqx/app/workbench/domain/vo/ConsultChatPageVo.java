package com.sqx.app.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 医患聊天分页（含沟通窗口状态） */
@Data
public class ConsultChatPageVo {

    @Schema(description = "是否仍可发消息")
    private Boolean canCommunicate;

    @Schema(description = "不可沟通时的提示")
    private String communicateTip;

    @Schema(description = "消息列表")
    private List<ConsultChatVo> list;

    @Schema(description = "总条数")
    private Long total;

    @Schema(description = "当前页")
    private Long page;

    @Schema(description = "每页条数")
    private Long limit;
}
