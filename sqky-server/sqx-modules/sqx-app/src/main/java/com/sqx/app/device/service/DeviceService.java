package com.sqx.app.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.device.domain.bo.*;
import com.sqx.app.device.domain.vo.*;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.List;

/** IoT 设备服务 */
public interface DeviceService {

    List<DeviceItemVo> listDevices(Long userId);

    void bindDevice(Long userId, DeviceBindBo bo);

    void unbindDevice(Long userId, Long deviceId);

    void report(DeviceReportBo bo);

    AppPageVo<DeviceAlertVo> alertList(Long userId, Integer page, Integer limit);

    IPage<DeviceModelVo> modelPage(DeviceModelPageBo bo);

    void saveModel(DeviceModelSaveBo bo);

    void updateModel(DeviceModelUpdateBo bo);

    DeviceModelVo modelInfo(DeviceModelInfoBo bo);

    void deleteModel(DeviceModelInfoBo bo);

    IPage<DeviceBindingVo> bindingPage(DeviceBindingPageBo bo);
}
