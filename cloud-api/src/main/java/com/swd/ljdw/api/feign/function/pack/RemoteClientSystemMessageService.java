package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteSystemMessageDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientSystemMessageService.PATH)
public interface RemoteClientSystemMessageService {

    String PATH = "/systemMessage";

    @PostMapping("/batchInsert")
    JsonResult<Integer> batchInsert(@RequestBody List<RemoteSystemMessageDto> dtoList);

}
