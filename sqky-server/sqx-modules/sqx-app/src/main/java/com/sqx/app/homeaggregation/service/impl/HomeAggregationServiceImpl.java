package com.sqx.app.homeaggregation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.activity.db.service.IActivityService;
import com.sqx.app.activity.domain.entity.Activity;
import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerActivityService;
import com.sqx.app.communitylife.volunteer.domain.entity.VolunteerActivity;
import com.sqx.app.help.domain.entity.HelpArticle;
import com.sqx.app.help.db.service.IHelpArticleService;
import com.sqx.app.homeaggregation.db.service.IHotSearchKeywordService;
import com.sqx.app.homeaggregation.domain.entity.HotSearchKeyword;
import com.sqx.app.homeaggregation.domain.vo.*;
import com.sqx.app.homeaggregation.service.HomeAggregationService;
import com.sqx.app.news.domain.entity.NewsArticle;
import com.sqx.app.news.db.service.INewsArticleService;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDishService;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDish;
import com.sqx.system.db.entity.Banner;
import com.sqx.system.db.service.IBannerService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HomeAggregationServiceImpl implements HomeAggregationService {

    @Resource
    private IBannerService iBannerService;
    @Resource
    private ActivityService activityService;
    @Resource
    private MessagesService messagesService;
    @Resource
    private IHotSearchKeywordService iHotSearchKeywordService;
    @Resource
    private IActivityService iActivityService;
    @Resource
    private INewsArticleService iNewsArticleService;
    @Resource
    private IHelpArticleService iHelpArticleService;
    @Resource
    private IVolunteerActivityService iVolunteerActivityService;
    @Resource
    private ICanteenDishService iCanteenDishService;
    @Resource
    private IUserService iUserService;

    @Override
    public HomeConfigVo getHomeConfig(Long userId) {
        HomeConfigVo vo = new HomeConfigVo();
        vo.setBanners(loadBanners(1));
        vo.setQuickEntries(loadQuickEntries());
        Long communityId = resolveCommunityId(userId);
        vo.setHotActivities(activityService.hotList(communityId));
        if (userId != null) {
            vo.setUnreadCount(messagesService.unreadCount(userId));
        } else {
            vo.setUnreadCount(0L);
        }
        return vo;
    }

    private Long resolveCommunityId(Long userId) {
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }

    @Override
    public List<String> hotSearchKeywords() {
        return iHotSearchKeywordService.list(new QueryWrapper<HotSearchKeyword>().lambda()
                        .eq(HotSearchKeyword::getStatus, 1)
                        .orderByAsc(HotSearchKeyword::getSort))
                .stream().map(HotSearchKeyword::getKeyword).collect(Collectors.toList());
    }

    @Override
    public AppPageVo<SearchResultVo> search(String keyword, String scope, Integer page, Integer limit, Long userId, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = limit == null || limit < 1 ? 10 : limit;
        List<SearchResultVo> all = new ArrayList<>();
        String scopeVal = StringUtils.trimToEmpty(scope);
        boolean activityOnly = "activity".equalsIgnoreCase(scopeVal);
        boolean serviceOnly = "service".equalsIgnoreCase(scopeVal);
        Long resolvedCommunityId = communityId != null ? communityId : resolveCommunityId(userId);
        String kw = StringUtils.trimToEmpty(keyword);
        if (StringUtils.isBlank(kw)) {
            return AppPageVo.of(new ArrayList<>(), 0L, (long) pageNum, (long) pageSize);
        }
        if ((activityOnly || serviceOnly) && resolvedCommunityId == null) {
            return AppPageVo.of(new ArrayList<>(), 0L, (long) pageNum, (long) pageSize);
        }

        HotCategory hot = resolveHotCategory(kw);
        if (serviceOnly) {
            // 服务页：食堂菜品 + 志愿活动
            if (hot == HotCategory.VOLUNTEER) {
                appendVolunteers(all, null, resolvedCommunityId);
            } else {
                appendDishes(all, kw, resolvedCommunityId);
                appendVolunteers(all, kw, resolvedCommunityId);
            }
        } else if (hot == HotCategory.ACTIVITY) {
            appendActivities(all, null, resolvedCommunityId);
        } else if (hot == HotCategory.VOLUNTEER) {
            appendVolunteers(all, null, resolvedCommunityId);
        } else if (hot == HotCategory.NEWS) {
            // 热门「健康资讯」按资讯列表返回（社区入口也放行）
            appendNews(all, null, resolvedCommunityId);
        } else {
            appendActivities(all, kw, activityOnly ? resolvedCommunityId : null);
            appendVolunteers(all, kw, activityOnly ? resolvedCommunityId : null);
            if (!activityOnly) {
                appendNews(all, kw, null);
                appendHelp(all, kw);
            }
        }

        int from = (pageNum - 1) * pageSize;
        int to = Math.min(from + pageSize, all.size());
        List<SearchResultVo> pageList = from >= all.size() ? new ArrayList<>() : all.subList(from, to);
        return AppPageVo.of(pageList, (long) all.size(), (long) pageNum, (long) pageSize);
    }

    /** 热门词是分类入口，不是标题关键字 */
    private HotCategory resolveHotCategory(String keyword) {
        if ("社区活动".equals(keyword) || "活动".equals(keyword)) {
            return HotCategory.ACTIVITY;
        }
        if ("志愿服务".equals(keyword) || "志愿活动".equals(keyword) || "志愿".equals(keyword)) {
            return HotCategory.VOLUNTEER;
        }
        if ("健康资讯".equals(keyword) || "资讯".equals(keyword) || "咨询".equals(keyword)) {
            return HotCategory.NEWS;
        }
        return HotCategory.NONE;
    }

    private void appendActivities(List<SearchResultVo> all, String titleLike, Long communityId) {
        LambdaQueryWrapper<Activity> qw = new LambdaQueryWrapper<>();
        qw.eq(Activity::getState, 1);
        if (StringUtils.isNotBlank(titleLike)) {
            qw.like(Activity::getTitle, titleLike);
        }
        if (communityId != null) {
            qw.eq(Activity::getCommunityId, communityId);
        }
        qw.orderByAsc(Activity::getSort).orderByDesc(Activity::getStartTime).last("LIMIT 20");
        iActivityService.list(qw)
                .forEach(a -> all.add(buildResult(a.getId(), "activity", a.getTitle(), a.getDescription(), a.getCover())));
    }

    private void appendVolunteers(List<SearchResultVo> all, String titleLike, Long communityId) {
        LambdaQueryWrapper<VolunteerActivity> qw = new LambdaQueryWrapper<>();
        qw.eq(VolunteerActivity::getState, 1);
        if (StringUtils.isNotBlank(titleLike)) {
            qw.like(VolunteerActivity::getTitle, titleLike);
        }
        if (communityId != null) {
            qw.eq(VolunteerActivity::getCommunityId, communityId);
        }
        qw.orderByAsc(VolunteerActivity::getSort).orderByDesc(VolunteerActivity::getStartTime).last("LIMIT 20");
        iVolunteerActivityService.list(qw)
                .forEach(v -> all.add(buildResult(v.getId(), "volunteer", v.getTitle(), v.getDescription(), v.getCover())));
    }

    private void appendNews(List<SearchResultVo> all, String titleLike, Long communityId) {
        LambdaQueryWrapper<NewsArticle> qw = new LambdaQueryWrapper<>();
        qw.eq(NewsArticle::getStatus, 1);
        if (StringUtils.isNotBlank(titleLike)) {
            qw.like(NewsArticle::getTitle, titleLike);
        }
        if (communityId != null) {
            qw.eq(NewsArticle::getCommunityId, communityId);
        }
        qw.orderByDesc(NewsArticle::getCreateTime).last("LIMIT 20");
        iNewsArticleService.list(qw)
                .forEach(n -> all.add(buildResult(n.getId(), "news", n.getTitle(), n.getSummary(), n.getCover())));
    }

    private void appendHelp(List<SearchResultVo> all, String titleLike) {
        iHelpArticleService.list(new QueryWrapper<HelpArticle>().lambda()
                        .eq(HelpArticle::getStatus, 1)
                        .like(HelpArticle::getTitle, titleLike)
                        .last("LIMIT 20"))
                .forEach(h -> all.add(buildResult(h.getId(), "help", h.getTitle(), null, null)));
    }

    private void appendDishes(List<SearchResultVo> all, String nameLike, Long communityId) {
        if (communityId == null) {
            return;
        }
        LambdaQueryWrapper<CanteenDish> qw = new LambdaQueryWrapper<>();
        qw.eq(CanteenDish::getStatus, 1)
                .eq(CanteenDish::getCommunityId, communityId);
        if (StringUtils.isNotBlank(nameLike)) {
            qw.like(CanteenDish::getName, nameLike);
        }
        qw.orderByAsc(CanteenDish::getSort).orderByDesc(CanteenDish::getId).last("LIMIT 20");
        iCanteenDishService.list(qw).forEach(d -> {
            String summary = d.getPrice() != null ? "¥" + d.getPrice().toPlainString() : d.getSubtitle();
            all.add(buildResult(d.getId(), "dish", d.getName(), summary, d.getCoverImage()));
        });
    }

    private enum HotCategory {
        ACTIVITY, VOLUNTEER, NEWS, NONE
    }

    private List<HomeBannerVo> loadBanners(int classify) {
        return iBannerService.list(new QueryWrapper<Banner>().lambda()
                        .eq(Banner::getClassify, classify)
                        .eq(Banner::getState, 1)
                        .orderByAsc(Banner::getSort)
                        .orderByDesc(Banner::getCreateTime))
                .stream().map(this::toBannerVo).collect(Collectors.toList());
    }

    private List<HomeQuickEntryVo> loadQuickEntries() {
        return iBannerService.list(new QueryWrapper<Banner>().lambda()
                        .eq(Banner::getClassify, 2)
                        .eq(Banner::getQuickEntry, 1)
                        .eq(Banner::getState, 1)
                        .orderByAsc(Banner::getSort)
                        .orderByDesc(Banner::getCreateTime))
                .stream().map(b -> {
                    HomeQuickEntryVo vo = new HomeQuickEntryVo();
                    vo.setId(b.getId());
                    vo.setName(b.getName());
                    vo.setImageUrl(b.getImageUrl());
                    vo.setJumpType(mapJumpType(b.getJumpType()));
                    vo.setJumpId(b.getJumpId());
                    vo.setJumpUrl(b.getUrl());
                    return vo;
                }).collect(Collectors.toList());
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

    /** jump_type: 1外链 2活动 3商品 4页面 5资讯 */
    private String mapJumpType(Integer jumpType) {
        if (jumpType == null) {
            return "url";
        }
        switch (jumpType) {
            case 2: return "activity";
            case 3: return "product";
            case 4: return "page";
            case 5: return "news";
            default: return "url";
        }
    }

    private SearchResultVo buildResult(Long id, String type, String title, String summary, String cover) {
        SearchResultVo vo = new SearchResultVo();
        vo.setId(id);
        vo.setType(type);
        vo.setTitle(title);
        vo.setSummary(summary);
        vo.setCover(cover);
        return vo;
    }
}
