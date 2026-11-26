package com.sqx.app.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统计明细列表项")
public class StatListItemVo {
    private String title;
    private String subtitle;
    private String value;
    private String extra;
}
