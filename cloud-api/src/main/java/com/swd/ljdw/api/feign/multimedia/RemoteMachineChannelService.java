package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqV2Dto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelResDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelResV2Dto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/27
 */
@FeignClient(value = ServiceName.MULTIMEDIA_SERVICE, path = RemoteMachineChannelService.PATH)
public interface RemoteMachineChannelService {

    String PATH = "/machineChannel";

    @PostMapping("/getMachineChannelInfo")
    JsonResult<List<RemoteMachineChannelResDto>> getMachineChannelInfo(@RequestBody RemoteMachineChannelReqDto reqDto);

    @PostMapping("/getMachineChannelInfoV2")
    JsonResult<List<RemoteMachineChannelResV2Dto>> getMachineChannelInfoV2(@RequestBody RemoteMachineChannelReqV2Dto reqDto);

}
