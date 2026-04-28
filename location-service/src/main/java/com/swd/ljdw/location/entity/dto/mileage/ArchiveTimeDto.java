package com.swd.ljdw.location.entity.dto.mileage;

public class ArchiveTimeDto {

    /**归档数据前*/
    private String beforArchiveStart;
    /**归档数据前*/
    private String beforArchiveEnd;

    /**归档数据范围 */
    private String archiveStartTime;
    /**归档数据范围 */
    private String archiveEndTime;

    /**时间大于归档数据时间*/
    private String afterArchiveStart;
    /**时间大于归档数据时间*/
    private String afterArchiveEnd;


    public String getBeforArchiveStart() {
        return beforArchiveStart;
    }

    public void setBeforArchiveStart(String beforArchiveStart) {
        this.beforArchiveStart = beforArchiveStart;
    }

    public String getBeforArchiveEnd() {
        return beforArchiveEnd;
    }

    public void setBeforArchiveEnd(String beforArchiveEnd) {
        this.beforArchiveEnd = beforArchiveEnd;
    }

    public String getArchiveStartTime() {
        return archiveStartTime;
    }

    public void setArchiveStartTime(String archiveStartTime) {
        this.archiveStartTime = archiveStartTime;
    }

    public String getArchiveEndTime() {
        return archiveEndTime;
    }

    public void setArchiveEndTime(String archiveEndTime) {
        this.archiveEndTime = archiveEndTime;
    }

    public String getAfterArchiveStart() {
        return afterArchiveStart;
    }

    public void setAfterArchiveStart(String afterArchiveStart) {
        this.afterArchiveStart = afterArchiveStart;
    }

    public String getAfterArchiveEnd() {
        return afterArchiveEnd;
    }

    public void setAfterArchiveEnd(String afterArchiveEnd) {
        this.afterArchiveEnd = afterArchiveEnd;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("ArchiveTimeDto{");
        sb.append("归档前开始时间（实时）='").append(beforArchiveStart).append('\'');
        sb.append(", 归档前结束时间（实时）='").append(beforArchiveEnd).append('\'');
        sb.append(", 归档开始时间 ='").append(archiveStartTime).append('\'');
        sb.append(", 归档结束时间 ='").append(archiveEndTime).append('\'');
        sb.append(", 归档后开始时间（实时）='").append(afterArchiveStart).append('\'');
        sb.append(", 归档后结束时间（实时）='").append(afterArchiveEnd).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
