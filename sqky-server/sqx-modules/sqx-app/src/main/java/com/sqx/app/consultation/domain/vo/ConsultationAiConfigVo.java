package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/** AI 参数（管理端） */
@Data
public class ConsultationAiConfigVo {

    private Long id;
    private String configKey;
    private String configName;
    private String configValue;
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
