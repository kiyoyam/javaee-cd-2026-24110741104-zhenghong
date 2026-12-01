package com.campus.errand.entity;

import java.time.LocalDateTime;

public class Evaluation {
    private long id;
    private long taskId;
    private long evaluatorId;
    private long evaluateeId;
    private int rating;
    private Integer speedRating;
    private Integer serviceRating;
    private Integer qualityRating;
    private String content;
    private String tags;
    private int anonymous;
    private LocalDateTime createTime;
    private String taskTitle;
    private String evaluatorName;
    private String evaluateeName;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }
    public long getEvaluatorId() { return evaluatorId; }
    public void setEvaluatorId(long evaluatorId) { this.evaluatorId = evaluatorId; }
    public long getEvaluateeId() { return evaluateeId; }
    public void setEvaluateeId(long evaluateeId) { this.evaluateeId = evaluateeId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public Integer getSpeedRating() { return speedRating; }
    public void setSpeedRating(Integer speedRating) { this.speedRating = speedRating; }
    public Integer getServiceRating() { return serviceRating; }
    public void setServiceRating(Integer serviceRating) { this.serviceRating = serviceRating; }
    public Integer getQualityRating() { return qualityRating; }
    public void setQualityRating(Integer qualityRating) { this.qualityRating = qualityRating; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public int getAnonymous() { return anonymous; }
    public void setAnonymous(int anonymous) { this.anonymous = anonymous; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public String getEvaluatorName() { return evaluatorName; }
    public void setEvaluatorName(String evaluatorName) { this.evaluatorName = evaluatorName; }
    public String getEvaluateeName() { return evaluateeName; }
    public void setEvaluateeName(String evaluateeName) { this.evaluateeName = evaluateeName; }
}
