package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.security.UserContext;
import com.campus.errand.service.SettlementService;
import com.campus.errand.vo.WalletVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 钱包余额查询接口。
 *
 * GET /api/wallet 同时返回 availableBalance（可用余额）与 frozenBalance（冻结余额），
 * 前端工作台/钱包页无需再发起额外请求。旧路径 GET /api/settlements/wallet 保留兼容。
 */
@RestController
@RequiredArgsConstructor
public class WalletController {

    private final SettlementService settlementService;

    @GetMapping("/api/wallet")
    public Result<WalletVO> wallet() {
        return Result.ok(settlementService.wallet(UserContext.userId()));
    }
}
