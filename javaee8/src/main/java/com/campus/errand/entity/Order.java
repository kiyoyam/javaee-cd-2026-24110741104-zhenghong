package com.campus.errand.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private long id;
    private long taskId;
    private long publisherId;
    private long runnerId;
    private BigDecimal reward;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
    private String taskTitle;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }
    public long getPublisherId() { return publisherId; }
    public void setPublisherId(long publisherId) { this.publisherId = publisherId; }
    public long getRunnerId() { return runnerId; }
    public void setRunnerId(long runnerId) { this.runnerId = runnerId; }
    public BigDecimal getReward() { return reward; }
    public void setReward(BigDecimal reward) { this.reward = reward; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
}
