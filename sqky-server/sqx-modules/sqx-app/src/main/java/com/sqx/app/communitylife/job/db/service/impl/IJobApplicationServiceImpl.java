package com.sqx.app.communitylife.job.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.job.db.mapper.JobApplicationMapper;
import com.sqx.app.communitylife.job.db.service.IJobApplicationService;
import com.sqx.app.communitylife.job.domain.entity.JobApplication;
import org.springframework.stereotype.Service;

@Service
public class IJobApplicationServiceImpl extends ServiceImpl<JobApplicationMapper, JobApplication> implements IJobApplicationService {
}
