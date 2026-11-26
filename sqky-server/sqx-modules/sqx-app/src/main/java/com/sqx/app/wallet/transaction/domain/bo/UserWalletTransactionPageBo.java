package com.sqx.app.wallet.transaction.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserWalletTransactionPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "交易类型: 1=充值, 2=消费, 3=退款, 4=提现, 5=系统调整")
    private Integer transactionType;

    @Schema(description = "资金流向: 1=收入, 2=支出；不传查全部")
    private Integer direction;
}
