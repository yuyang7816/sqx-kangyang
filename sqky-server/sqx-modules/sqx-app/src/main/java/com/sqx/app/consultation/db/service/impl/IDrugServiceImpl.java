package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.DrugMapper;
import com.sqx.app.consultation.db.service.IDrugService;
import com.sqx.app.consultation.domain.entity.Drug;
import org.springframework.stereotype.Service;

@Service
public class IDrugServiceImpl extends ServiceImpl<DrugMapper, Drug> implements IDrugService {
}