package com.sqx.app.communitylife.job.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.communitylife.job.domain.entity.JobPosting;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobPostingMapper extends BaseMapper<JobPosting> {
}
