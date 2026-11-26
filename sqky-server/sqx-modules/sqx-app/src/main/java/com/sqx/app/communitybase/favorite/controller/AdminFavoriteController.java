package com.sqx.app.communitybase.favorite.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.favorite.domain.vo.FavoriteVo;
import com.sqx.app.communitybase.favorite.service.FavoriteService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "管理端-用户收藏", description = "管理端按用户查询收藏（只读）")
@RestController
@RequestMapping("/admin/favorites")
public class AdminFavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @Operation(summary = "按用户分页查询收藏")
    @PostMapping("page")
    public Result<IPage<FavoriteVo>> page(@RequestBody Map<String, Object> body) {
        Long userId = requireUserId(body.get("userId"));
        String type = body.get("type") != null ? body.get("type").toString() : null;
        Integer page = toInt(body.get("page"), 1);
        Integer limit = toInt(body.get("limit"), 10);
        return Result.success(favoriteService.list(userId, type, page, limit));
    }

    private static Long requireUserId(Object raw) {
        if (raw == null || String.valueOf(raw).trim().isEmpty()) {
            throw new BizException("用户id不能为空");
        }
        return Long.valueOf(String.valueOf(raw));
    }

    private static Integer toInt(Object raw, int defaultVal) {
        if (raw == null || String.valueOf(raw).trim().isEmpty()) {
            return defaultVal;
        }
        return Integer.valueOf(String.valueOf(raw));
    }
}
