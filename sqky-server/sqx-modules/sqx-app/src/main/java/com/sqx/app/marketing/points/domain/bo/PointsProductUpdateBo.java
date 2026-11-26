package com.sqx.app.marketing.points.domain.bo;

import lombok.Data;

@Data
public class PointsProductUpdateBo {
    private Long id;
    private String productCode;
    private String name;
    private String categoryCode;
    private String categoryName;
    private String image;
    private Integer pointsCost;
    private Integer stock;
    private String detailHtml;
    private Integer status;
    private Integer sort;
}
