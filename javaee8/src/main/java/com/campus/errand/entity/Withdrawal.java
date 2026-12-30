package com.campus.errand.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Withdrawal {
    private long id;
    private long userId;
    private BigDecimal amount;
    private BigDecimal fee;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
    private String username;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getFee() { return fee == null ? BigDecimal.ZERO : fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }
    public BigDecimal getActualAmount() {
        if (amount == null || "REJECTED".equals(status)) return BigDecimal.ZERO;
        return amount.subtract(getFee());
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getHandleTime() { return handleTime; }
    public void setHandleTime(LocalDateTime handleTime) { this.handleTime = handleTime; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    private static final java.time.format.DateTimeFormatter FMT =
            java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm");

    public String getCreateTimeText() {
        return createTime == null ? "—" : createTime.format(FMT);
    }

    public String getStatusText() {
        switch (status == null ? "" : status) {
            case "PENDING": return "待审批";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已驳回";
            default: return status;
        }
    }
}
