package com.sqx.app.communitylife.job.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.job.db.mapper.JobPostingMapper;
import com.sqx.app.communitylife.job.db.service.IJobPostingService;
import com.sqx.app.communitylife.job.domain.entity.JobPosting;
import org.springframework.stereotype.Service;

@Service
public class IJobPostingServiceImpl extends ServiceImpl<JobPostingMapper, JobPosting> implements IJobPostingService {
}
