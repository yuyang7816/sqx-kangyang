package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** AI 参数分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ConsultationAiConfigPageBo extends PageParam {

    @Schema(description = "配置键")
    private String configKey;

    @Schema(description = "配置名称")
    private String configName;
}
