package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.ConsultationAiConfigMapper;
import com.sqx.app.consultation.db.service.IConsultationAiConfigService;
import com.sqx.app.consultation.domain.entity.ConsultationAiConfig;
import org.springframework.stereotype.Service;

@Service
public class IConsultationAiConfigServiceImpl extends ServiceImpl<ConsultationAiConfigMapper, ConsultationAiConfig> implements IConsultationAiConfigService {
}