package com.campus.errand.service.impl;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 提现手续费边界测试：1% 四舍五入到分，最低 1.00 元，从申请金额中内扣。
 */
class WithdrawalFeeTest {

    @Test
    void feeIsOnePercentRoundedHalfUp() {
        assertEquals(new BigDecimal("1.51"), SettlementServiceImpl.withdrawalFee(new BigDecimal("150.50")));
        assertEquals(new BigDecimal("2.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("200.00")));
        assertEquals(new BigDecimal("10.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("1000.00")));
        assertEquals(new BigDecimal("1.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("100.01")));
    }

    @Test
    void feeHasOneYuanFloor() {
        assertEquals(new BigDecimal("1.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("0.01")));
        assertEquals(new BigDecimal("1.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("2.50")));
        assertEquals(new BigDecimal("1.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("99.99")));
        assertEquals(new BigDecimal("1.00"), SettlementServiceImpl.withdrawalFee(new BigDecimal("100.00")));
    }
}
