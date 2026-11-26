package com.sqx.app.communitybase.favorite.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.communitybase.favorite.domain.vo.FavoriteVo;
import com.sqx.app.communitybase.favorite.service.FavoriteService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户端-收藏", description = "用户端-收藏")
@RestController
@RequestMapping("/app/favorites")
public class AppFavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @Login
    @Operation(summary = "收藏列表")
    @GetMapping("list")
    public Result<IPage<FavoriteVo>> list(@RequestAttribute Long userId,
                                           @RequestParam(required = false) String type,
                                           @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(favoriteService.list(userId, type, page, limit));
    }

    @Login
    @Operation(summary = "切换收藏状态")
    @PostMapping("toggle")
    public Result<Map<String, Object>> toggle(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        String type = (String) body.get("type");
        Long targetId = Long.valueOf(body.get("targetId").toString());
        String targetTitle = body.get("targetTitle") != null ? body.get("targetTitle").toString() : null;
        String targetImage = body.get("targetImage") != null ? body.get("targetImage").toString() : null;
        boolean favorited = favoriteService.toggle(userId, type, targetId, targetTitle, targetImage);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return Result.success(result);
    }

    @Login
    @Operation(summary = "查询收藏状态")
    @GetMapping("check")
    public Result<Map<String, Object>> check(@RequestAttribute Long userId,
                                              @RequestParam String type,
                                              @RequestParam Long targetId) {
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favoriteService.isFavorited(userId, type, targetId));
        return Result.success(result);
    }
}
