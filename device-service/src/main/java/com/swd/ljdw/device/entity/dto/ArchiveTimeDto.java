package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 * @author admin
 */
@Data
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
}
