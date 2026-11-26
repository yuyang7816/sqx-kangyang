package com.sqx.app.facade.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.facade.domain.bo.FacadeWithdrawBO;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.facade.domain.vo.DistributionEarnItemVo;
import com.sqx.app.facade.domain.vo.DistributionEarningsSummaryVo;
import com.sqx.app.facade.domain.vo.DistributionInfoVo;
import com.sqx.app.facade.domain.vo.DistributionOrderVo;
import com.sqx.app.facade.domain.vo.DistributionTeamMemberVo;
import com.sqx.app.facade.domain.vo.DistributionTeamSummaryVo;
import com.sqx.app.facade.service.DistributionFacadeService;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordSaveBo;
import com.sqx.app.referral.withdraw.service.WithdrawRecordService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * UniApp 分销 API Facade（别名路由，原 /app/referral/* 路径保持可用）
 */
@Tag(name = "Facade-分销", description = "UniApp /app/distribution/* 别名")
@RestController
@RequestMapping("/app/distribution")
public class DistributionFacadeController {

    @Resource
    private DistributionFacadeService distributionFacadeService;
    @Resource
    private WithdrawRecordService withdrawRecordService;

    @Login
    @Operation(summary = "分销信息")
    @GetMapping("info")
    public Result<DistributionInfoVo> info(@RequestAttribute Long userId) {
        return Result.success(distributionFacadeService.info(userId));
    }

    @Login
    @Operation(summary = "分销订单/收益列表")
    @GetMapping("orders")
    public Result<AppPageVo<DistributionOrderVo>> orders(@RequestAttribute Long userId,
                                                        @RequestParam(defaultValue = "1") Integer page,
                                                        @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(distributionFacadeService.orders(userId, page, limit));
    }

    @Login
    @Operation(summary = "发起提现")
    @PostMapping("withdraw")
    public Result<Void> withdraw(@RequestAttribute Long userId, @RequestBody FacadeWithdrawBO bo) {
        WithdrawRecordSaveBo saveBo = new WithdrawRecordSaveBo();
        saveBo.setUserId(userId);
        saveBo.setAmount(bo.getAmount());
        saveBo.setAccountType(1);
        withdrawRecordService.saveInfo(saveBo);
        return Result.success();
    }

    @Login
    @Operation(summary = "我的推广二维码（邀请码）")
    @GetMapping("qrcode")
    public Result<Map<String, String>> qrcode(@RequestAttribute Long userId) {
        return Result.success(distributionFacadeService.qrcode(userId));
    }

    @Login
    @Operation(summary = "团队数据概览")
    @GetMapping("team/summary")
    public Result<DistributionTeamSummaryVo> teamSummary(@RequestAttribute Long userId) {
        return Result.success(distributionFacadeService.teamSummary(userId));
    }

    @Login
    @Operation(summary = "团队成员列表（按层级）")
    @GetMapping("team/members")
    public Result<AppPageVo<DistributionTeamMemberVo>> teamMembers(@RequestAttribute Long userId,
                                                                  @RequestParam(defaultValue = "1") Integer level,
                                                                  @RequestParam(defaultValue = "1") Integer page,
                                                                  @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(distributionFacadeService.teamMembers(userId, level, page, limit));
    }

    @Login
    @Operation(summary = "收益概览")
    @GetMapping("earnings/summary")
    public Result<DistributionEarningsSummaryVo> earningsSummary(@RequestAttribute Long userId) {
        return Result.success(distributionFacadeService.earningsSummary(userId));
    }

    @Login
    @Operation(summary = "收益明细列表（按层级）")
    @GetMapping("earnings/list")
    public Result<AppPageVo<DistributionEarnItemVo>> earnings(@RequestAttribute Long userId,
                                                             @RequestParam(defaultValue = "1") Integer level,
                                                             @RequestParam(defaultValue = "1") Integer page,
                                                             @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(distributionFacadeService.earnings(userId, level, page, limit));
    }
}
