package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * UniApp 分页响应结构（list 字段对齐移动端）
 */
@Data
public class AppPageVo<T> {

    @Schema(description = "数据列表")
    private List<T> list;

    @Schema(description = "总条数")
    private Long total;

    @Schema(description = "当前页")
    private Long page;

    @Schema(description = "每页条数")
    private Long limit;

    public static <T> AppPageVo<T> of(List<T> list, long total, long page, long limit) {
        AppPageVo<T> vo = new AppPageVo<>();
        vo.setList(list);
        vo.setTotal(total);
        vo.setPage(page);
        vo.setLimit(limit);
        return vo;
    }
}
