package com.sqx.app.mallcommerce.service;

import com.sqx.app.mallcommerce.domain.bo.AftersaleAuditBo;
import com.sqx.app.mallcommerce.domain.bo.AftersaleConfirmRefundBo;
import com.sqx.app.mallcommerce.domain.bo.AftersaleSubmitBo;
import com.sqx.app.mallcommerce.domain.vo.AftersaleVo;

import java.util.List;
import java.util.Map;

public interface AftersaleService {

    List<Map<String, String>> reasons();

    AftersaleVo submit(Long userId, AftersaleSubmitBo bo);

    AftersaleVo detail(Long userId, Long id);

    void fillReturn(Long userId, Long id, String trackNo, String expressCompany);

    void audit(AftersaleAuditBo bo);

    /** 确认退款（退货退款：用户已寄回，status=returning） */
    void confirmRefund(AftersaleConfirmRefundBo bo);
}
