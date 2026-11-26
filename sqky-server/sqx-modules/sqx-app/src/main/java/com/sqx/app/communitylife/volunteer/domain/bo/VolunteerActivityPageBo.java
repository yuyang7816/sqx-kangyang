package com.sqx.app.communitylife.volunteer.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 志愿活动分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class VolunteerActivityPageBo extends PageParam {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "活动状态")
    private Integer status;

    @Schema(description = "上架状态")
    private Integer state;

    @Schema(description = "所属社区ID，空=全部")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;
}
