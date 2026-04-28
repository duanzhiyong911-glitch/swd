package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LJY
 */
@Data
public class AttachmentBatchVo extends AttachmentBatchPo {
    /**
     * 附件
     */
    @ApiModelProperty(value = "附件列表")
    private List<AttachmentPo> attachmentList;
}
