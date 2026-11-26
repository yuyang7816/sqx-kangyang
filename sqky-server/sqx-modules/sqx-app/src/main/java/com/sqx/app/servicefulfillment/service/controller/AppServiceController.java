package com.sqx.app.servicefulfillment.service.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.servicefulfillment.service.domain.bo.ServiceBookBo;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceEntryVo;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceItemVo;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceSlotVo;
import com.sqx.app.servicefulfillment.service.service.ServiceBookingBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@Tag(name = "移动端-上门服务", description = "UniApp /app/service/*")
@RestController
@RequestMapping("/app/service")
public class AppServiceController {

    @Resource
    private ServiceBookingBizService serviceBookingBizService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "服务 Tab 入口聚合（食堂/邻里/报修/志愿）")
    @GetMapping("entries")
    public Result<List<ServiceEntryVo>> entries() {
        return Result.success(defaultEntries());
    }

    @Operation(summary = "服务项目列表")
    @GetMapping("items")
    public Result<List<ServiceItemVo>> items(@RequestParam(required = false) Long communityId,
                                              @RequestAttribute(required = false) Long userId) {
        return Result.success(serviceBookingBizService.items(resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "可预约时段")
    @GetMapping("slots")
    public Result<List<ServiceSlotVo>> slots(@RequestParam(required = false) Long serviceId,
                                              @RequestParam(required = false) String date) {
        return Result.success(serviceBookingBizService.slots(serviceId, date));
    }

    @Login
    @Operation(summary = "提交预约")
    @PostMapping("book")
    public Result<CreateOrderResultVo> book(@RequestAttribute Long userId,
                                             @RequestBody @Validated ServiceBookBo bo) {
        return Result.success(serviceBookingBizService.book(userId, bo));
    }

    @Login
    @Operation(summary = "提交服务评价")
    @PostMapping("review")
    public Result<Void> review(@RequestAttribute Long userId,
                                @RequestBody @Validated com.sqx.app.servicefulfillment.service.domain.bo.ServiceReviewBo bo) {
        serviceBookingBizService.submitReview(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "评价详情")
    @GetMapping("review/detail")
    public Result<com.sqx.app.servicefulfillment.service.domain.vo.ServiceReviewVo> reviewDetail(
            @RequestAttribute Long userId, @RequestParam String orderId) {
        return Result.success(serviceBookingBizService.reviewDetail(userId, orderId));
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

    private List<ServiceEntryVo> defaultEntries() {
        return Arrays.asList(
                entry("canteen", "社区食堂", "https://tu.mianyazuju.com/2026/08/28/3e139bc6-76eb-4fde-a508-071656dd6f11.png", "/pages/canteen/index", "#E8F5E9"),
                // 与首页金刚区 sqx-grid-neighbor 同图标资源，保证尺寸观感一致
                entry("neighbor", "邻里互助", "https://tu.mianyazuju.com/2026/08/28/7d5f1248-c7bc-4ee3-9adf-84bc9765438a.png", "/pages/neighbor/index", "#E3F2FD"),
                entry("repair", "社区报修", "https://tu.mianyazuju.com/2026/08/28/a5679f38-fa0d-491d-adce-09ef46fa520f.png", "/pages/repair/index", "#FFF3E0"),
                entry("volunteer", "志愿服务", "https://tu.mianyazuju.com/2026/08/28/5cc72761-0ae6-485c-b900-43b918896911.png", "/pages/volunteer/index", "#FCE4EC")
        );
    }

    private ServiceEntryVo entry(String id, String name, String icon, String route, String color) {
        ServiceEntryVo vo = new ServiceEntryVo();
        vo.setId(id);
        vo.setName(name);
        vo.setIcon(icon);
        vo.setRoute(route);
        vo.setColor(color);
        vo.setEnabled(true);
        return vo;
    }
}
