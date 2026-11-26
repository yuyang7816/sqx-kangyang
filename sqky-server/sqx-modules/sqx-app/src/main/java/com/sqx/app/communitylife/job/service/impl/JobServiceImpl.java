package com.sqx.app.communitylife.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.app.communitylife.job.db.service.IJobApplicationService;
import com.sqx.app.communitylife.job.db.service.IJobPostingService;
import com.sqx.app.communitylife.job.domain.bo.*;
import com.sqx.app.communitylife.job.domain.entity.JobApplication;
import com.sqx.app.communitylife.job.domain.entity.JobPosting;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.communitylife.job.service.JobService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {

    @Resource
    private IJobPostingService iJobPostingService;
    @Resource
    private IJobApplicationService iJobApplicationService;
    @Resource
    private IUserService iUserService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private DictEnumService dictEnumService;

    @Override
    public AppPageVo<JobPostingVo> appList(String category, String keyword, Integer page, Integer limit, Long userId, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        if (communityId == null) {
            return AppPageVo.of(Collections.emptyList(), 0L, (long) pageNum, size);
        }
        Page<JobPosting> p = new Page<>(pageNum, size);
        QueryWrapper<JobPosting> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(JobPosting::getState, 1)
                .eq(JobPosting::getStatus, 1)
                .eq(JobPosting::getCommunityId, communityId)
                .eq(StringUtils.isNotBlank(category), JobPosting::getCategory, category)
                .and(StringUtils.isNotBlank(keyword), w -> w.like(JobPosting::getTitle, keyword)
                        .or().like(JobPosting::getCompanyName, keyword))
                .orderByAsc(JobPosting::getSort)
                .orderByDesc(JobPosting::getCreateTime);
        IPage<JobPosting> entityPage = iJobPostingService.page(p, qw);
        List<JobPostingVo> list = entityPage.getRecords().stream()
                .map(j -> toAppVo(j, userId))
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public JobPostingVo appDetail(String jobCode, Long userId) {
        JobPosting job = getByCode(jobCode);
        if (job == null || !Objects.equals(job.getState(), 1)) {
            throw new BizException(AppError.JOB_NOT_FOUND);
        }
        return toAppVo(job, userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void apply(JobApplyBo bo, Long userId) {
        JobPosting job = getByCode(bo.getJobCode());
        if (job == null || !Objects.equals(job.getState(), 1)) {
            throw new BizException(AppError.JOB_NOT_FOUND);
        }
        if (job.getStatus() != null && job.getStatus() != 1) {
            throw new BizException("该岗位已暂停或结束招聘");
        }
        if (userId != null && Objects.equals(userId, job.getPublisherUserId())) {
            throw new BizException(AppError.JOB_OWN_POST_APPLY);
        }
        UserEntity user = iUserService.getById(userId);
        if (user != null && Objects.equals(user.getIsServiceStaff(), 1)) {
            throw new BizException(AppError.JOB_STAFF_APPLY);
        }
        long exists = iJobApplicationService.count(new QueryWrapper<JobApplication>().lambda()
                .eq(JobApplication::getJobId, job.getId())
                .eq(JobApplication::getUserId, userId));
        if (exists > 0) {
            throw new BizException(AppError.JOB_ALREADY_APPLIED);
        }
        JobApplication application = new JobApplication();
        application.setJobId(job.getId());
        application.setJobCode(job.getJobCode());
        application.setUserId(userId);
        if (user != null) {
            application.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            application.setUserPhone(user.getPhone());
        }
        application.setIntro(bo.getIntro());
        application.setStatus(1);
        application.setApplyTime(LocalDateTime.now());
        iJobApplicationService.save(application);

        JobPosting update = new JobPosting();
        update.setId(job.getId());
        update.setApplyCount((job.getApplyCount() == null ? 0 : job.getApplyCount()) + 1);
        iJobPostingService.updateById(update);

        notificationTemplateService.sendJobApplySuccess(userId, job.getJobCode(), job.getTitle());
    }

    @Override
    public AppPageVo<JobApplicationVo> myApplications(Long userId, Integer page, Integer limit) {
        long pageNum = page == null || page < 1 ? 1L : page.longValue();
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<JobApplication> p = new Page<>(pageNum, size);
        IPage<JobApplication> entityPage = iJobApplicationService.page(p, new QueryWrapper<JobApplication>().lambda()
                .eq(JobApplication::getUserId, userId)
                .orderByDesc(JobApplication::getApplyTime));
        List<JobApplicationVo> list = entityPage.getRecords().stream().map(this::toApplicationVo)
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public List<DictItemVo> categories() {
        return dictEnumService.jobCategories();
    }

    @Override
    public void saveJob(JobPostingSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        String code = StringUtils.isNotBlank(bo.getJobCode()) ? bo.getJobCode() : "JB" + GenUtil.genOrderNo();
        long exists = iJobPostingService.count(new QueryWrapper<JobPosting>().lambda()
                .eq(JobPosting::getJobCode, code));
        if (exists > 0) {
            throw new BizException("岗位编码已存在");
        }
        JobPosting entity = new JobPosting();
        BeanUtils.copyProperties(bo, entity);
        entity.setJobCode(code);
        entity.setApplyCount(0);
        entity.setStatus(1);
        entity.setState(1);
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        iJobPostingService.save(entity);
    }

    @Override
    public void updateJob(JobPostingUpdateBo bo) {
        JobPosting existing = iJobPostingService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.JOB_NOT_FOUND);
        }
        JobPosting entity = new JobPosting();
        BeanUtils.copyProperties(bo, entity);
        iJobPostingService.updateById(entity);
    }

    @Override
    public IPage<JobPostingVo> adminJobPage(JobPostingPageBo bo) {
        Page<JobPosting> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<JobPosting> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getJobCode()), JobPosting::getJobCode, bo.getJobCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), JobPosting::getTitle, bo.getTitle())
                .eq(StringUtils.isNotBlank(bo.getCategory()), JobPosting::getCategory, bo.getCategory())
                .like(StringUtils.isNotBlank(bo.getCompanyName()), JobPosting::getCompanyName, bo.getCompanyName())
                .eq(Objects.nonNull(bo.getStatus()), JobPosting::getStatus, bo.getStatus())
                .eq(Objects.nonNull(bo.getState()), JobPosting::getState, bo.getState())
                .eq(Objects.nonNull(bo.getCommunityId()), JobPosting::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getPublisherUserId()), JobPosting::getPublisherUserId, bo.getPublisherUserId())
                .orderByAsc(JobPosting::getSort)
                .orderByDesc(JobPosting::getCreateTime);
        return iJobPostingService.page(page, qw).convert(j -> toAppVo(j, null));
    }

    @Override
    public JobPostingVo adminJobInfo(JobPostingInfoBo bo) {
        JobPosting job = iJobPostingService.getById(bo.getId());
        if (job == null) {
            throw new BizException(AppError.JOB_NOT_FOUND);
        }
        return toAppVo(job, null);
    }

    @Override
    public void deleteJob(JobPostingInfoBo bo) {
        iJobPostingService.removeById(bo.getId());
    }

    @Override
    public IPage<JobApplicationVo> adminApplicationPage(JobApplicationPageBo bo) {
        Page<JobApplication> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<JobApplication> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getJobCode()), JobApplication::getJobCode, bo.getJobCode())
                .like(StringUtils.isNotBlank(bo.getUserPhone()), JobApplication::getUserPhone, bo.getUserPhone())
                .eq(Objects.nonNull(bo.getStatus()), JobApplication::getStatus, bo.getStatus())
                .orderByDesc(JobApplication::getApplyTime);
        if (StringUtils.isNotBlank(bo.getJobTitle())) {
            List<Long> jobIds = iJobPostingService.list(new QueryWrapper<JobPosting>().lambda()
                            .like(JobPosting::getTitle, bo.getJobTitle()))
                    .stream().map(JobPosting::getId).collect(Collectors.toList());
            if (jobIds.isEmpty()) {
                return new Page<>();
            }
            qw.lambda().in(JobApplication::getJobId, jobIds);
        }
        return iJobApplicationService.page(page, qw).convert(this::toApplicationVo);
    }

    private JobPosting getByCode(String jobCode) {
        if (StringUtils.isBlank(jobCode)) {
            return null;
        }
        return iJobPostingService.getOne(new QueryWrapper<JobPosting>().lambda()
                .eq(JobPosting::getJobCode, jobCode)
                .last("LIMIT 1"));
    }

    private JobPostingVo toAppVo(JobPosting entity, Long userId) {
        JobPostingVo vo = new JobPostingVo();
        BeanUtils.copyProperties(entity, vo);
        if (userId != null) {
            long count = iJobApplicationService.count(new QueryWrapper<JobApplication>().lambda()
                    .eq(JobApplication::getJobId, entity.getId())
                    .eq(JobApplication::getUserId, userId));
            vo.setHasApplied(count > 0);
            vo.setOwnPost(Objects.equals(userId, entity.getPublisherUserId()));
        } else {
            vo.setOwnPost(false);
        }
        return vo;
    }

    private JobApplicationVo toApplicationVo(JobApplication app) {
        JobApplicationVo vo = new JobApplicationVo();
        BeanUtils.copyProperties(app, vo);
        JobPosting job = iJobPostingService.getById(app.getJobId());
        if (job != null) {
            vo.setJobTitle(job.getTitle());
            String salary = StringUtils.defaultString(job.getSalary());
            String unit = StringUtils.defaultString(job.getSalaryUnit());
            vo.setSalaryText(StringUtils.isBlank(unit) ? salary : salary + unit);
        }
        if (app.getUserId() != null) {
            UserEntity user = iUserService.getById(app.getUserId());
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                if (StringUtils.isBlank(vo.getUserName())) {
                    vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
                }
                if (StringUtils.isBlank(vo.getUserPhone())) {
                    vo.setUserPhone(user.getPhone());
                }
            }
        }
        return vo;
    }
}
