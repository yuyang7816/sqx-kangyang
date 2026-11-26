package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.ConsultationMapper;
import com.sqx.app.consultation.db.service.IConsultationService;
import com.sqx.app.consultation.domain.entity.Consultation;
import org.springframework.stereotype.Service;

@Service
public class IConsultationServiceImpl extends ServiceImpl<ConsultationMapper, Consultation> implements IConsultationService {
}