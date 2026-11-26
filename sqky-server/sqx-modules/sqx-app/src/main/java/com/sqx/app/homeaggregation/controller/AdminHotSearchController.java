package com.sqx.app.homeaggregation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.homeaggregation.db.service.IHotSearchKeywordService;
import com.sqx.app.homeaggregation.domain.entity.HotSearchKeyword;
import com.sqx.common.core.domain.Result;
import com.sqx.common.mybatis.domain.PageParam;
import com.sqx.common.mybatis.utils.PageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Tag(name = "管理端-热搜词", description = "管理端-热搜词配置")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/hotSearch")
public class AdminHotSearchController {

    @Resource
    private IHotSearchKeywordService iHotSearchKeywordService;

    @Operation(summary = "新增热搜词")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated HotSearchSaveBo bo) {
        HotSearchKeyword entity = new HotSearchKeyword();
        entity.setKeyword(bo.getKeyword());
        entity.setSort(bo.getSort() != null ? bo.getSort() : 0);
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : 1);
        iHotSearchKeywordService.save(entity);
        return Result.success();
    }

    @Operation(summary = "热搜词分页")
    @PostMapping("page")
    public Result<IPage<HotSearchKeyword>> page(@RequestBody @Validated HotSearchPageBo bo) {
        Page<HotSearchKeyword> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<HotSearchKeyword> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getKeyword()), HotSearchKeyword::getKeyword, bo.getKeyword())
                .eq(Objects.nonNull(bo.getStatus()), HotSearchKeyword::getStatus, bo.getStatus())
                .orderByAsc(HotSearchKeyword::getSort);
        return Result.success(iHotSearchKeywordService.page(page, qw));
    }

    @Operation(summary = "更新热搜词")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated HotSearchUpdateBo bo) {
        HotSearchKeyword entity = new HotSearchKeyword();
        entity.setId(bo.getId());
        entity.setKeyword(bo.getKeyword());
        entity.setSort(bo.getSort());
        entity.setStatus(bo.getStatus());
        iHotSearchKeywordService.updateById(entity);
        return Result.success();
    }

    @Operation(summary = "删除热搜词")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated HotSearchInfoBo bo) {
        iHotSearchKeywordService.removeById(bo.getId());
        return Result.success();
    }

    @Data
    static class HotSearchSaveBo {
        @NotBlank(message = "热搜词不能为空")
        private String keyword;
        private Integer sort;
        private Integer status;
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    static class HotSearchPageBo extends PageParam {
        private String keyword;
        private Integer status;
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    static class HotSearchUpdateBo extends HotSearchSaveBo {
        @NotNull(message = "ID不能为空")
        private Long id;
    }

    @Data
    static class HotSearchInfoBo {
        @NotNull(message = "ID不能为空")
        private Long id;
    }
}
