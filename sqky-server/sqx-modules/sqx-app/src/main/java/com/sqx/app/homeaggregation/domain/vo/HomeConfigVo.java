package com.sqx.app.homeaggregation.domain.vo;

import com.sqx.app.activity.domain.vo.HotActivityVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 首页聚合配置（对齐 uniapp apiHomeConfig）
 */
@Data
public class HomeConfigVo {

    @Schema(description = "轮播 Banner 列表")
    private List<HomeBannerVo> banners;

    @Schema(description = "金刚区快捷入口")
    private List<HomeQuickEntryVo> quickEntries;

    @Schema(description = "热门活动")
    private List<HotActivityVo> hotActivities;

    @Schema(description = "未读消息数（登录用户）")
    private Long unreadCount;
}
