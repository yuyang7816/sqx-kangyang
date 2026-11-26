package com.sqx.app.servicefulfillment.canteen.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.servicefulfillment.canteen.domain.bo.CanteenOrderBo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDeliveryConfigVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDishDetailVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDishListVo;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "移动端-食堂订餐", description = "UniApp /app/canteen/*")
@RestController
@RequestMapping("/app/canteen")
public class AppCanteenController {

    @Resource
    private CanteenService canteenService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "食堂菜单列表")
    @GetMapping("menu")
    public Result<AppPageVo<CanteenDishListVo>> menu(@RequestParam(required = false) String date,
                                                      @RequestParam(required = false) String meal,
                                                      @RequestParam(required = false) String category,
                                                      @RequestParam(defaultValue = "1") Integer page,
                                                      @RequestParam(defaultValue = "10") Integer limit,
                                                      @RequestParam(required = false) Integer pageSize,
                                                      @RequestParam(required = false) Long communityId,
                                                      @RequestAttribute(required = false) Long userId) {
        Integer size = pageSize != null && pageSize > 0 ? pageSize : limit;
        return Result.success(canteenService.menu(date, meal, category, page, size,
                resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "菜品详情")
    @GetMapping("dish")
    public Result<CanteenDishDetailVo> dish(@RequestParam Long id,
                                             @RequestAttribute(required = false) Long userId) {
        return Result.success(canteenService.dishDetail(id, userId));
    }

    @Login
    @Operation(summary = "食堂送餐配置（按绑定社区）")
    @GetMapping("delivery-config")
    public Result<CanteenDeliveryConfigVo> deliveryConfig(@RequestAttribute Long userId) {
        return Result.success(canteenService.deliveryConfig(userId));
    }

    @Login
    @Operation(summary = "食堂下单")
    @PostMapping("order")
    public Result<CreateOrderResultVo> order(@RequestAttribute Long userId,
                                              @RequestBody @Validated CanteenOrderBo bo) {
        return Result.success(canteenService.createOrder(userId, bo));
    }

    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
