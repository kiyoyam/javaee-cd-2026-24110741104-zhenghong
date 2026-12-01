package com.campus.errand.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Task {
    private long id;
    private long publisherId;
    private Long runnerId;
    private String title;
    private String description;
    private String category;
    private BigDecimal reward;
    private String pickupAddress;
    private String deliveryAddress;
    private LocalDateTime deadline;
    private String status;
    private String cancelReason;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;

    private String publisherName;
    private String runnerName;
    private String myRole;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getPublisherId() { return publisherId; }
    public void setPublisherId(long publisherId) { this.publisherId = publisherId; }
    public Long getRunnerId() { return runnerId; }
    public void setRunnerId(Long runnerId) { this.runnerId = runnerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getReward() { return reward; }
    public void setReward(BigDecimal reward) { this.reward = reward; }
    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    public String getRunnerName() { return runnerName; }
    public void setRunnerName(String runnerName) { this.runnerName = runnerName; }
    public String getMyRole() { return myRole; }
    public void setMyRole(String myRole) { this.myRole = myRole; }

    private static final java.time.format.DateTimeFormatter FMT =
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static String text(java.time.LocalDateTime value) {
        return value == null ? "—" : value.format(FMT);
    }

    public String getDeadlineText() { return text(deadline); }
    public String getCreateTimeText() { return text(createTime); }
    public String getCompleteTimeText() { return text(completeTime); }

    public boolean isUrgent() {
        if (deadline == null || !"PENDING".equals(status)) {
            return false;
        }
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        return deadline.isAfter(now) && deadline.isBefore(now.plusHours(24));
    }

    public String getDeadlineHint() {
        if (deadline == null) {
            return "无截止时间";
        }
        long minutes = java.time.Duration.between(java.time.LocalDateTime.now(), deadline).toMinutes();
        if (minutes <= 0) {
            return "已截止";
        }
        if (minutes < 60) {
            return "剩 " + minutes + " 分钟";
        }
        if (minutes < 1440) {
            return "剩 " + (minutes / 60) + " 小时";
        }
        return "剩 " + (minutes / 1440) + " 天";
    }

    public String getStatusText() {
        switch (status == null ? "" : status) {
            case "PENDING": return "待接单";
            case "ACCEPTED": return "已接单";
            case "IN_PROGRESS": return "配送中";
            case "FINISHED": return "待确认";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }
}
