package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 医生分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DoctorPageBo extends PageParam {

    @Schema(description = "医生编码")
    private String doctorCode;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "科室")
    private String dept;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
