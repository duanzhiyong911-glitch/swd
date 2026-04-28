package com.swd.ljdw.user.entity.pojo.business;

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
        sb.append("beforArchiveStart='").append(beforArchiveStart).append('\'');
        sb.append(", beforArchiveEnd='").append(beforArchiveEnd).append('\'');
        sb.append(", archiveStartTime='").append(archiveStartTime).append('\'');
        sb.append(", archiveEndTime='").append(archiveEndTime).append('\'');
        sb.append(", afterArchiveStart='").append(afterArchiveStart).append('\'');
        sb.append(", afterArchiveEnd='").append(afterArchiveEnd).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
