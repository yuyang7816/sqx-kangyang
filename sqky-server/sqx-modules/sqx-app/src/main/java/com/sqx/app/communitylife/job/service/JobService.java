package com.sqx.app.communitylife.job.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitylife.job.domain.bo.*;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.List;

public interface JobService {

    AppPageVo<JobPostingVo> appList(String category, String keyword, Integer page, Integer limit, Long userId, Long communityId);

    JobPostingVo appDetail(String jobCode, Long userId);

    void apply(JobApplyBo bo, Long userId);

    AppPageVo<JobApplicationVo> myApplications(Long userId, Integer page, Integer limit);

    List<DictItemVo> categories();

    void saveJob(JobPostingSaveBo bo);

    void updateJob(JobPostingUpdateBo bo);

    IPage<JobPostingVo> adminJobPage(JobPostingPageBo bo);

    JobPostingVo adminJobInfo(JobPostingInfoBo bo);

    void deleteJob(JobPostingInfoBo bo);

    IPage<JobApplicationVo> adminApplicationPage(JobApplicationPageBo bo);
}
