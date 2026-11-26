package com.sqx.app.communitybase.community.domain.vo;

import com.sqx.app.communitybase.community.domain.entity.Community;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CommunityVo extends Community {

    @Schema(description = "距当前用户距离（米），需传入用户经纬度")
    private Long distanceMeters;

    @Schema(description = "距当前用户距离文案，如 1.2公里")
    private String distanceText;
}
