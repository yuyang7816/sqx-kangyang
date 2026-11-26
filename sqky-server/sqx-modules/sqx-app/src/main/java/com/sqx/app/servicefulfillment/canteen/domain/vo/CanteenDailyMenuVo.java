package com.sqx.app.servicefulfillment.canteen.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 管理端每日排菜 VO */
@Data
public class CanteenDailyMenuVo {

    private Long id;

    private Long communityId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate menuDate;

    private String mealType;
    private Long dishId;
    private String dishCode;
    private String dishName;
    /** 菜品封面（来自菜品库） */
    private String coverImage;
    private String category;
    private BigDecimal price;
    private Integer soldOut;
    private Integer sort;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
