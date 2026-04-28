package com.swd.ljdw.function.pack.entity.dto.mid;

/**
 * 首页消息，报警、站内、活动消息汇总
 */
public class ActivityUserMsgDigestDto {


    private Long userId;

    private Integer primaryKind;

    private Integer minorKind;

    private Long activityId;

    /**
     * 活动关联编号
     */
    private Long relationId;

    private int userType;

    private String title;

    private Boolean readFlag;

    private String detailId;
    /**扩展数据*/
    private String exData;

    private String createTime;

    /** 用户显示名称 */
    private String name;

    private String alarmId;

    private String machineName;

    private int alarmType;

    private Boolean isNew;

    public Boolean getNew() {
        return isNew;
    }

    public void setNew(Boolean aNew) {
        isNew = aNew;
    }

    public String getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(String alarmId) {
        this.alarmId = alarmId;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public int getAlarmType() {
        return alarmType;
    }

    public void setAlarmType(int alarmType) {
        this.alarmType = alarmType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getPrimaryKind() {
        return primaryKind;
    }

    public void setPrimaryKind(Integer primaryKind) {
        this.primaryKind = primaryKind;
    }

    public Integer getMinorKind() {
        return minorKind;
    }

    public void setMinorKind(Integer minorKind) {
        this.minorKind = minorKind;
    }

    public Long getRelationId() {
        return relationId;
    }

    public void setRelationId(Long relationId) {
        this.relationId = relationId;
    }

    public int getUserType() {
        return userType;
    }

    public void setUserType(int userType) {
        this.userType = userType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Boolean getReadFlag() {
        return readFlag;
    }

    public void setReadFlag(Boolean readFlag) {
        this.readFlag = readFlag;
    }

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getExData() {
        return exData;
    }

    public void setExData(String exData) {
        this.exData = exData;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }
}
