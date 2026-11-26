package com.sqx.app.mallcommerce.domain.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 管理端商品 VO */
@Data
public class AdminProductVo {

    private Long id;
    private String productCode;
    private String categoryCode;
    private String categoryName;
    private String name;
    private String coverImage;
    private String images;
    private BigDecimal price;
    private BigDecimal originPrice;
    private Integer sold;
    private Integer stock;
    private String detailHtml;
    private String specJson;
    private String assurances;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
