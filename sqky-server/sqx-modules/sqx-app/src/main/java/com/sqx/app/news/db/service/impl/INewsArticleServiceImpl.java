package com.sqx.app.news.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.news.db.mapper.NewsArticleMapper;
import com.sqx.app.news.db.service.INewsArticleService;
import com.sqx.app.news.domain.entity.NewsArticle;
import org.springframework.stereotype.Service;

@Service
public class INewsArticleServiceImpl extends ServiceImpl<NewsArticleMapper, NewsArticle> implements INewsArticleService {
}
