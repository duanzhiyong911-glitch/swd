package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 附件
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteAttachmentService.PATH)
public interface RemoteAttachmentService {

    String PATH = "/attachmentBatch";

    /**
     * 通过附件批次id查询附件
     * @return
     */
    @PostMapping("/getByAttachBatchId")
    JsonResult<RemoteAttachmentResDto> getByAttachBatchId(@RequestBody RemoteAttachmentReqDto remoteAttachmentReqDto);

    @PostMapping("/getByAttachBatchIds")
    JsonResult<RemoteAttachmentResDto> getByAttachBatchIds(@RequestBody RemoteAttachmentReqDto remoteAttachmentReqDto);

}
