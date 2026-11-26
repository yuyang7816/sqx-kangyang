package com.sqx.app.news.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.news.domain.entity.NewsCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NewsCategoryMapper extends BaseMapper<NewsCategory> {
}
