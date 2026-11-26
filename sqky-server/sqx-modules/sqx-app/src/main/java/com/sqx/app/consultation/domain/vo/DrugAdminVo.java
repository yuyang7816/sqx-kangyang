package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 药品（管理端） */
@Data
public class DrugAdminVo {

    private Long id;
    private String drugCode;
    private String name;
    private String usage;
    private String indication;
    private String notes;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
