package com.sqx.app.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "折线图")
public class LineChartVo {
    private List<String> categories = new ArrayList<>();
    private List<Series> series = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Series {
        private String name;
        private List<BigDecimal> data = new ArrayList<>();
    }
}
