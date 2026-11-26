package com.sqx.app.communitybase.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitybase.community.domain.vo.CommunityFuncMenuVo;
import com.sqx.app.communitybase.community.domain.vo.CommunityNoticeVo;
import com.sqx.app.communitybase.community.domain.vo.CommunityOverviewVo;
import com.sqx.app.communitybase.community.service.CommunityOverviewService;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborPostVo;
import com.sqx.app.communitylife.neighbor.service.NeighborService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.homeaggregation.domain.vo.HomeBannerVo;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.service.NewsService;
import com.sqx.system.db.entity.Banner;
import com.sqx.system.db.service.IBannerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 社区 Tab 聚合实现 */
@Service
public class CommunityOverviewServiceImpl implements CommunityOverviewService {

    @Resource
    private IBannerService iBannerService;
    @Resource
    private ActivityService activityService;
    @Resource
    private NeighborService neighborService;
    @Resource
    private NewsService newsService;
    @Resource
    private MessagesService messagesService;
    @Resource
    private IUserService iUserService;
    @Resource
    private ICommunityService iCommunityService;

    @Override
    public CommunityOverviewVo overview(Long userId, Long communityId) {
        Long resolvedCommunityId = communityId;
        if (resolvedCommunityId == null && userId != null) {
            UserEntity user = iUserService.getById(userId);
            if (user != null) {
                resolvedCommunityId = user.getCommunityId();
            }
        }
        CommunityOverviewVo vo = new CommunityOverviewVo();
        if (resolvedCommunityId != null) {
            Community community = iCommunityService.getById(resolvedCommunityId);
            if (community != null) {
                vo.setCommunityName(community.getCommunityName());
                vo.setCommunityLogo(community.getLogo());
            }
        }
        vo.setBanners(loadCommunityBanners());
        vo.setHotActivities(activityService.hotList(resolvedCommunityId));
        vo.setRegisteringActivityCount(activityService.countRegistering(resolvedCommunityId));
        vo.setNeighborHighlights(resolvedCommunityId == null
                ? Collections.emptyList()
                : loadNeighborHighlights(userId, resolvedCommunityId));
        vo.setNewsEntries(resolvedCommunityId == null
                ? Collections.emptyList()
                : loadNewsEntries(resolvedCommunityId));
        vo.setNewsCount(newsService.countPublished(resolvedCommunityId));
        vo.setFuncMenus(defaultFuncMenus());
        vo.setNotices(loadNotices(resolvedCommunityId));
        vo.setNoticeCount(newsService.countNotices(resolvedCommunityId));
        if (userId != null) {
            vo.setUnreadCount(messagesService.unreadCount(userId));
        } else {
            vo.setUnreadCount(0L);
        }
        return vo;
    }

    private List<HomeBannerVo> loadCommunityBanners() {
        List<Banner> banners = iBannerService.list(new QueryWrapper<Banner>().lambda()
                .eq(Banner::getClassify, 3)
                .eq(Banner::getState, 1)
                .orderByAsc(Banner::getSort)
                .orderByDesc(Banner::getCreateTime));
        if (banners.isEmpty()) {
            banners = iBannerService.list(new QueryWrapper<Banner>().lambda()
                    .eq(Banner::getClassify, 1)
                    .eq(Banner::getState, 1)
                    .orderByAsc(Banner::getSort)
                    .last("LIMIT 5"));
        }
        return banners.stream().map(this::toBannerVo).collect(Collectors.toList());
    }

    private List<NeighborPostVo> loadNeighborHighlights(Long userId, Long communityId) {
        AppPageVo<NeighborPostVo> page = neighborService.appList(null, null, 1, userId, communityId);
        if (page == null || page.getList() == null) {
            return new ArrayList<>();
        }
        return page.getList().stream().limit(4).collect(Collectors.toList());
    }

    private List<NewsArticleVo> loadNewsEntries(Long communityId) {
        AppPageVo<NewsArticleVo> page = newsService.appList("recommend", 1, communityId);
        if (page == null || page.getList() == null) {
            return new ArrayList<>();
        }
        return page.getList().stream().limit(3).collect(Collectors.toList());
    }

    private List<CommunityNoticeVo> loadNotices(Long communityId) {
        if (communityId == null) {
            return new ArrayList<>();
        }
        AppPageVo<NewsArticleVo> page = newsService.appList("notice", 1, 5, communityId);
        if (page == null || page.getList() == null) {
            return new ArrayList<>();
        }
        return page.getList().stream().map(a -> {
            CommunityNoticeVo notice = new CommunityNoticeVo();
            notice.setId(a.getId());
            notice.setTitle(a.getTitle());
            if (a.getPublishDate() != null) {
                notice.setPublishTime(a.getPublishDate().atStartOfDay());
            }
            return notice;
        }).collect(Collectors.toList());
    }

    /**
     * 社区功能入口图标取自 banner.classify=2（经 /file/upload 入库），不再使用端上 /static 设计图。
     */
    private List<CommunityFuncMenuVo> defaultFuncMenus() {
        Map<String, String> icons = loadQuickEntryIcons();
        return Arrays.asList(
                menu("activity", "社区活动", icons.get("sqx-grid-activity"), "#E8F9EF", "/pages/activity/index"),
                menu("neighbor", "邻里信息", icons.get("sqx-grid-neighbor"), "#FFF3E8", "/pages/neighbor/index"),
                menu("repair", "社区报修", icons.get("sqx-grid-repair"), "#E8F0FE", "/pages/repair/index"),
                menu("volunteer", "志愿服务", icons.get("sqx-grid-volunteer"), "#F3EFFE", "/pages/volunteer/index"),
                menu("job", "灵活就业", icons.get("sqx-grid-job"), "#FEF3E8", "/pages/job/index"),
                menu("news", "健康资讯", icons.get("sqx-grid-health-data"), "#FEECEC", "/pages/news/index")
        );
    }

    private Map<String, String> loadQuickEntryIcons() {
        List<Banner> banners = iBannerService.list(new QueryWrapper<Banner>().lambda()
                .eq(Banner::getClassify, 2)
                .eq(Banner::getState, 1));
        Map<String, String> map = new HashMap<>();
        for (Banner b : banners) {
            if (b.getDescription() != null && b.getImageUrl() != null) {
                map.put(b.getDescription(), b.getImageUrl());
            }
        }
        return map;
    }

    private CommunityFuncMenuVo menu(String key, String name, String icon, String bgColor, String url) {
        CommunityFuncMenuVo vo = new CommunityFuncMenuVo();
        vo.setKey(key);
        vo.setName(name);
        vo.setIcon(icon);
        vo.setBgColor(bgColor);
        vo.setUrl(url);
        return vo;
    }

    private HomeBannerVo toBannerVo(Banner banner) {
        HomeBannerVo vo = new HomeBannerVo();
        vo.setId(banner.getId());
        vo.setName(banner.getName());
        vo.setImageUrl(banner.getImageUrl());
        vo.setJumpType(mapJumpType(banner.getJumpType()));
        vo.setJumpId(banner.getJumpId());
        vo.setJumpUrl(banner.getUrl());
        return vo;
    }

    private String mapJumpType(Integer jumpType) {
        if (jumpType == null) {
            return "url";
        }
        switch (jumpType) {
            case 2:
                return "activity";
            case 3:
                return "product";
            case 4:
                return "page";
            case 5:
                return "news";
            default:
                return "url";
        }
    }
}
