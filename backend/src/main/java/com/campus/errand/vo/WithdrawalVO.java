package com.campus.errand.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录视图对象
 */
@Data
public class WithdrawalVO {

    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private BigDecimal amount;
    /** 从申请金额中内扣的手续费（1%，最低 1 元） */
    private BigDecimal fee;
    /** 到账金额：PENDING 为预计到账 amount-fee；APPROVED 为实际到账 amount-fee；REJECTED 为 0（全额退回） */
    private BigDecimal actualAmount;
    /** PENDING/APPROVED/REJECTED */
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
