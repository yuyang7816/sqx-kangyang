package com.sqx.app.communitylife.repair.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/** 提交报修 */
@Data
public class RepairSubmitBo {

    @NotBlank(message = "报修类型不能为空")
    @Schema(description = "报修类型")
    private String repairType;

    @NotBlank(message = "报修位置不能为空")
    @Schema(description = "报修位置")
    private String location;

    @NotBlank(message = "问题描述不能为空")
    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "现场照片")
    private List<String> images;

    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话")
    private String contactPhone;
}
