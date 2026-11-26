package com.sqx.app.communitylife.volunteer.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 志愿活动更新 */
@EqualsAndHashCode(callSuper = true)
@Data
public class VolunteerActivityUpdateBo extends VolunteerActivitySaveBo {

    @NotNull(message = "活动ID不能为空")
    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动状态：1报名中 2已满 3已结束")
    private Integer status;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;
}
