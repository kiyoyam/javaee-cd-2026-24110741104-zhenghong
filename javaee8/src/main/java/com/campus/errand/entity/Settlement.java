package com.campus.errand.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Settlement {
    private long id;
    private long taskId;
    private long publisherId;
    private long runnerId;
    private BigDecimal amount;
    private String type;
    private String remark;
    private LocalDateTime createTime;
    private String taskTitle;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }
    public long getPublisherId() { return publisherId; }
    public void setPublisherId(long publisherId) { this.publisherId = publisherId; }
    public long getRunnerId() { return runnerId; }
    public void setRunnerId(long runnerId) { this.runnerId = runnerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getCreateTimeText() {
        return createTime == null ? "—"
                : createTime.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"));
    }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
}
