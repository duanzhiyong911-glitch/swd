package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCode;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCodeQueryDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteBarCodeService.PATH)
public interface RemoteBarCodeService {

    String PATH = "/barCode";

    @PostMapping("/query")
    JsonResult<List<RemoteBarCode>> query(@RequestBody RemoteBarCodeQueryDto dto);

    @PostMapping("/queryCount")
    JsonResult<Integer> queryCount(@RequestBody RemoteBarCodeQueryDto dto);

}
