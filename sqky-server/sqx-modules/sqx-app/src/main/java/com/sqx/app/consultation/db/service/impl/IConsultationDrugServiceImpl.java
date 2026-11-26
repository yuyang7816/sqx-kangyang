package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.ConsultationDrugMapper;
import com.sqx.app.consultation.db.service.IConsultationDrugService;
import com.sqx.app.consultation.domain.entity.ConsultationDrug;
import org.springframework.stereotype.Service;

@Service
public class IConsultationDrugServiceImpl extends ServiceImpl<ConsultationDrugMapper, ConsultationDrug> implements IConsultationDrugService {
}