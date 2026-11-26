package com.sqx.app.activity.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 活动分页查询
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityPageBo extends PageParam {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "活动类型")
    private String activityType;

    @Schema(description = "活动状态：1报名中 2名额紧张 3已结束")
    private Integer status;

    @Schema(description = "首页推荐：0否 1是")
    private Integer homeRecommend;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;
}
