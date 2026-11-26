package com.sqx.app.marketing.groupbuy.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.groupbuy.domain.bo.GroupJoinBo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyDetailVo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyListVo;
import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "移动端-拼团", description = "UniApp /app/groupbuy/*")
@RestController
@RequestMapping("/app/groupbuy")
public class AppGroupBuyController {

    @Resource
    private GroupBuyService groupBuyService;

    @Operation(summary = "拼团/秒杀列表")
    @GetMapping("list")
    public Result<AppPageVo<GroupBuyListVo>> list(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer limit,
                                                   @RequestAttribute(required = false) Long userId) {
        return Result.success(groupBuyService.appList(page, limit, userId));
    }

    @Operation(summary = "拼团详情")
    @GetMapping("detail")
    public Result<GroupBuyDetailVo> detail(@RequestParam Long id,
                                           @RequestAttribute(required = false) Long userId) {
        return Result.success(groupBuyService.appDetail(id, userId));
    }

    @Login
    @Operation(summary = "参团下单")
    @PostMapping("join")
    public Result<CreateOrderResultVo> join(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        GroupJoinBo bo = new GroupJoinBo();
        if (body.get("groupId") != null) {
            bo.setGroupId(Long.valueOf(body.get("groupId").toString()));
        }
        if (body.get("addressId") != null) {
            bo.setAddressId(Long.valueOf(body.get("addressId").toString()));
        }
        if (body.get("quantity") != null) {
            bo.setQuantity(Integer.valueOf(body.get("quantity").toString()));
        }
        return Result.success(groupBuyService.join(userId, bo));
    }
}
