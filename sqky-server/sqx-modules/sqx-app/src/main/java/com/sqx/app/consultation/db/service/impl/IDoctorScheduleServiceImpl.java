package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.DoctorScheduleMapper;
import com.sqx.app.consultation.db.service.IDoctorScheduleService;
import com.sqx.app.consultation.domain.entity.DoctorSchedule;
import org.springframework.stereotype.Service;

@Service
public class IDoctorScheduleServiceImpl extends ServiceImpl<DoctorScheduleMapper, DoctorSchedule> implements IDoctorScheduleService {
}