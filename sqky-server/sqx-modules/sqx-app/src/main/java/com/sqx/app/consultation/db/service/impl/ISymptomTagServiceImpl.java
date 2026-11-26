package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.SymptomTagMapper;
import com.sqx.app.consultation.db.service.ISymptomTagService;
import com.sqx.app.consultation.domain.entity.SymptomTag;
import org.springframework.stereotype.Service;

@Service
public class ISymptomTagServiceImpl extends ServiceImpl<SymptomTagMapper, SymptomTag> implements ISymptomTagService {
}