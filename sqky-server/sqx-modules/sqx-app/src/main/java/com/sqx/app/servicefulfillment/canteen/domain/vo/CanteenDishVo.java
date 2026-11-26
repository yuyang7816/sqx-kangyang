package com.sqx.app.servicefulfillment.canteen.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 管理端菜品 VO */
@Data
public class CanteenDishVo {

    private Long id;
    private String dishCode;
    private Long communityId;
    private String name;
    private String subtitle;
    private String category;
    private String mealType;
    private BigDecimal price;
    private BigDecimal originPrice;
    private String coverImage;
    private String images;
    private String tags;
    private String nutrition;
    private String detail;
    private Integer status;
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
