-- ============================================================
-- 提现手续费规则升级脚本（v3）
-- 在已有 campus_errand 库上执行一次；新建库直接跑 campus_errand.sql 就不需要它
-- 用途：为 withdrawal 表增加 fee 列，支持提现申请手续费 1%（最低 1 元，从申请金额内扣）；
--       同时允许退款流水 settlement.runner_id 为 NULL（待接单取消时尚无跑腿员）
-- 变更范围：ALTER withdrawal 新增 1 列 + ALTER settlement 将 runner_id 改为可空；不新建表，表总数仍为 6 张
-- 历史数据说明：已有提现记录 fee 默认 0.00（按旧规则不补扣手续费）；仅对执行脚本后的
--               新提现申请按新规则计算手续费
-- ============================================================
USE `campus_errand`;

ALTER TABLE `withdrawal`
    ADD COLUMN `fee` DECIMAL(12,2) NOT NULL DEFAULT 0.00
        COMMENT '手续费（申请金额1%，最低1元，内扣）' AFTER `amount`;

-- 同时修复“待接单状态取消任务”的退款流水：此时尚无跑腿员，runner_id 必须允许为 NULL
ALTER TABLE `settlement`
    MODIFY COLUMN `runner_id` BIGINT DEFAULT NULL
        COMMENT '跑腿员ID（取消退款且尚无跑腿员时可为空）';
