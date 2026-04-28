package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteClientFunctionOverlayService.PATH)
public interface RemoteClientFunctionOverlayService {

    String PATH = "/client/functionOverlay";

    @PostMapping("/getVoiceBalanceByQuality")
    JsonResult<RemoteClientVoiceQualityVo> getVoiceBalanceByQuality(@RequestBody RemoteClientVoiceQualityDto remoteClientVoiceQualityDto);

    @PostMapping("/getVoiceBalance")
    JsonResult<RemoteClientVoiceBalanceVo> getVoiceBalance(@RequestBody RemoteClientVoiceBalanceDto voiceBalanceDto);

    @PostMapping("/updateExpTime")
    JsonResult<Void> updateExpTime(@RequestBody RemoteClientFunctionOverlayUpdateDto updateDto);

    @GetMapping("/getAvailableVoices")
    JsonResult<List<RemoteClientVoiceBalanceVo>> getAvailableVoices(@RequestParam("carId") Long carId,
                                                                    @RequestParam("funcId") Long funcId,
                                                                    @RequestParam("time") String time);

    @GetMapping("/validVoiceUnlimited")
    JsonResult<Boolean> validVoiceUnlimited(@RequestParam("carId") Long carId,
                                            @RequestParam("funcId") Long funcId,
                                            @RequestParam("time") String time);

    @PostMapping("/updateVoiceTime")
    JsonResult<Integer> updateVoiceTime(@RequestBody RemoteClientVoiceUsedDto usedDto);

}
