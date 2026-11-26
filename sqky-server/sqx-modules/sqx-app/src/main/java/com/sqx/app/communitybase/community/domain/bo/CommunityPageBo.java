package com.sqx.app.communitybase.community.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 社区分页查询
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommunityPageBo extends PageParam {

    @Schema(description = "社区编码")
    private String communityCode;

    @Schema(description = "社区名称")
    private String communityName;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;
}
