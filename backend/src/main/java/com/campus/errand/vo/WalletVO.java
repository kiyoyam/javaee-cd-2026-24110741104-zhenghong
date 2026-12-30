package com.campus.errand.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 钱包视图对象
 */
@Data
public class WalletVO {

    /** 可用余额（兼容旧字段 balance；新接口同时返回 availableBalance） */
    private BigDecimal balance;
    /** 可用余额（与 balance 同值，供 GET /wallet 使用） */
    private BigDecimal availableBalance;
    private BigDecimal frozenBalance;
    /** 累计收入（跑腿结算到账） */
    private BigDecimal totalIncome;
    /** 累计支出（发布任务支出） */
    private BigDecimal totalExpense;
    /** 累计提现（APPROVED 的申请金额合计；手续费已包含在申请金额内） */
    private BigDecimal totalWithdrawn;
    /** 完成接单数 */
    private Long completedOrders;
}
