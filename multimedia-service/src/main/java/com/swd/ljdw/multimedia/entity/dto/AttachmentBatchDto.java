package com.swd.ljdw.multimedia.entity.dto;

import com.swd.ljdw.multimedia.entity.dto.res.AttachmentBatchResDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LJY
 */
@Data
public class AttachmentBatchDto extends AttachmentBatchResDto {
    /**
     * 附件
     */
    @ApiModelProperty(value = "附件列表")
    private List<AttachmentPo> attachmentList;
}
