package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.DoctorLeaveMapper;
import com.sqx.app.consultation.db.service.IDoctorLeaveService;
import com.sqx.app.consultation.domain.entity.DoctorLeave;
import org.springframework.stereotype.Service;

@Service
public class IDoctorLeaveServiceImpl extends ServiceImpl<DoctorLeaveMapper, DoctorLeave> implements IDoctorLeaveService {
}
