package com.sqx.app.workbench.service;

import com.sqx.app.workbench.domain.bo.ConsultChatSendBo;
import com.sqx.app.workbench.domain.bo.ConsultationCompleteBo;
import com.sqx.app.workbench.domain.bo.ServiceTaskActionBo;
import com.sqx.app.workbench.domain.vo.ConsultChatPageVo;
import com.sqx.app.workbench.domain.vo.WorkbenchRolesVo;
import com.sqx.app.workbench.domain.vo.WorkbenchTaskVo;

import java.util.List;

public interface WorkbenchService {

    WorkbenchRolesVo roles(Long userId);

    List<WorkbenchTaskVo> tasks(Long userId, String tab);

    void completeConsultation(Long userId, ConsultationCompleteBo bo);

    void startService(Long userId, ServiceTaskActionBo bo);

    void completeService(Long userId, ServiceTaskActionBo bo);

    ConsultChatPageVo chatList(Long userId, Long consultId, Integer page, Integer limit);

    void chatMarkRead(Long userId, Long consultId);

    void chatSend(Long userId, ConsultChatSendBo bo);
}
