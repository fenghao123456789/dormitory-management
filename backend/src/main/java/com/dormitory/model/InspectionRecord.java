package com.dormitory.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检查记录
 */
public class InspectionRecord {
    private Long id;
    private Long planId;
    private Long roomId;
    private String roomNumber;
    private String buildingName;
    private Long inspectorId;
    private String inspectorName;
    private String type; // SAFETY, HYGIENE, COMPREHENSIVE
    private BigDecimal score; // 评分 0-100
    private Integer result; // 0=合格, 1=需整改, 2=不合格
    private String items; // JSON格式检查项详情
    private String photos; // 照片URL，逗号分隔
    private String remark;
    private Integer status; // 0=待整改, 1=已整改, 2=已审核
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime inspectTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime rectifyDeadline;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime rectifyTime;
    private String rectifyPhotos;
    private String rectifyRemark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    
    public Long getInspectorId() { return inspectorId; }
    public void setInspectorId(Long inspectorId) { this.inspectorId = inspectorId; }
    
    public String getInspectorName() { return inspectorName; }
    public void setInspectorName(String inspectorName) { this.inspectorName = inspectorName; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    
    public Integer getResult() { return result; }
    public void setResult(Integer result) { this.result = result; }
    
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    
    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }
    
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    
    public LocalDateTime getInspectTime() { return inspectTime; }
    public void setInspectTime(LocalDateTime inspectTime) { this.inspectTime = inspectTime; }
    
    public LocalDateTime getRectifyDeadline() { return rectifyDeadline; }
    public void setRectifyDeadline(LocalDateTime rectifyDeadline) { this.rectifyDeadline = rectifyDeadline; }
    
    public LocalDateTime getRectifyTime() { return rectifyTime; }
    public void setRectifyTime(LocalDateTime rectifyTime) { this.rectifyTime = rectifyTime; }
    
    public String getRectifyPhotos() { return rectifyPhotos; }
    public void setRectifyPhotos(String rectifyPhotos) { this.rectifyPhotos = rectifyPhotos; }
    
    public String getRectifyRemark() { return rectifyRemark; }
    public void setRectifyRemark(String rectifyRemark) { this.rectifyRemark = rectifyRemark; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}