package com.sqx.app.news.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.news.db.mapper.NewsCategoryMapper;
import com.sqx.app.news.db.service.INewsCategoryService;
import com.sqx.app.news.domain.entity.NewsCategory;
import org.springframework.stereotype.Service;

@Service
public class INewsCategoryServiceImpl extends ServiceImpl<NewsCategoryMapper, NewsCategory> implements INewsCategoryService {
}
