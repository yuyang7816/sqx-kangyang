package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.DoctorMapper;
import com.sqx.app.consultation.db.service.IDoctorService;
import com.sqx.app.consultation.domain.entity.Doctor;
import org.springframework.stereotype.Service;

@Service
public class IDoctorServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements IDoctorService {
}