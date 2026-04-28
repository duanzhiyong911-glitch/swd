package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteAttachmentReqDto {

    /** 序列号 */
    private String serNO;
    /** 状态 */
    private Integer state;
    /** 回复时间 */
    private Date respTime;
    /** 附件批次id */
    private String attachmentBatchId;

}
