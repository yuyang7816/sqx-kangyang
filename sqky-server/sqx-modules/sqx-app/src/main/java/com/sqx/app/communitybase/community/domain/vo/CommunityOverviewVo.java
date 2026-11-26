package com.sqx.app.communitybase.community.domain.vo;

import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborPostVo;
import com.sqx.app.homeaggregation.domain.vo.HomeBannerVo;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 社区 Tab 聚合数据 VO（对齐 uniapp pages/community/index） */
@Data
public class CommunityOverviewVo {

    @Schema(description = "社区 Banner 轮播")
    private List<HomeBannerVo> banners;

    @Schema(description = "当前社区 Logo")
    private String communityLogo;

    @Schema(description = "当前社区名称")
    private String communityName;

    @Schema(description = "社区公告（本社区公开通知，非个人消息）")
    private List<CommunityNoticeVo> notices;

    @Schema(description = "热门活动")
    private List<HotActivityVo> hotActivities;

    @Schema(description = "邻里精选")
    private List<NeighborPostVo> neighborHighlights;

    @Schema(description = "健康资讯入口")
    private List<NewsArticleVo> newsEntries;

    @Schema(description = "正在报名的活动数（本社区）")
    private Integer registeringActivityCount;

    @Schema(description = "已发布健康资讯总数（本社区）")
    private Integer newsCount;

    @Schema(description = "社区公告总数")
    private Integer noticeCount;

    @Schema(description = "未读消息数（登录用户）")
    private Long unreadCount;

    @Schema(description = "功能入口网格")
    private List<CommunityFuncMenuVo> funcMenus;
}
