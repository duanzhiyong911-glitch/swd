package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionOverlayService;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientVoiceBalanceVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ToClientFunctionVo;
import com.swd.ljdw.function.pack.service.FunctionOverlayService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-功能叠加")
@RestController
@RequestMapping(RemoteClientFunctionOverlayService.PATH)
public class ClientFunctionOverlayController implements RemoteClientFunctionOverlayService {

    @Autowired
    private FunctionService functionService;
    @Autowired
    private FunctionOverlayService functionOverlayService;

    @Override
    @GetMapping("/getVoiceBalanceByQuality")
    public JsonResult<RemoteClientVoiceQualityVo> getVoiceBalanceByQuality(@RequestBody RemoteClientVoiceQualityDto remoteClientVoiceQualityDto) {
        ToClientFunctionVo functionVo = functionService.getVoiceBalance(remoteClientVoiceQualityDto.getCarId(), remoteClientVoiceQualityDto.getVoiceQuality(), remoteClientVoiceQualityDto.getUserId());
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(functionVo, RemoteClientVoiceQualityVo.class));
    }

    @Override
    @PostMapping("/getVoiceBalance")
    public JsonResult<RemoteClientVoiceBalanceVo> getVoiceBalance(@RequestBody RemoteClientVoiceBalanceDto voiceBalanceDto) {
        ClientVoiceBalanceVo voiceBalanceVo = functionOverlayService.getVoiceBalance(voiceBalanceDto.getCarId(), voiceBalanceDto.getFuncId(), voiceBalanceDto.getTime());
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(voiceBalanceVo, RemoteClientVoiceBalanceVo.class));
    }

    @Override
    @PostMapping("/updateExpTime")
    public JsonResult<Void> updateExpTime(@RequestBody RemoteClientFunctionOverlayUpdateDto updateDto) {
        functionOverlayService.updateExpTime(updateDto.getId(), updateDto.getExpTime());
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getAvailableVoices")
    public JsonResult<List<RemoteClientVoiceBalanceVo>> getAvailableVoices(@RequestParam("carId") Long carId,
                                                                           @RequestParam("funcId") Long funcId,
                                                                           @RequestParam("time") String time) {
        List<ClientVoiceBalanceVo> availableVoices = functionOverlayService.getAvailableVoices(carId, funcId, time);
        return JsonResponseUtil.succ(BeanUtil.copyToList(availableVoices, RemoteClientVoiceBalanceVo.class));
    }

    @Override
    @GetMapping("/validVoiceUnlimited")
    public JsonResult<Boolean> validVoiceUnlimited(@RequestParam("carId") Long carId,
                                                   @RequestParam("funcId") Long funcId,
                                                   @RequestParam("time") String time) {
        return JsonResponseUtil.succ(functionOverlayService.validVoiceUnlimited(carId, funcId, time));
    }

    @Override
    @PostMapping("/updateVoiceTime")
    public JsonResult<Integer> updateVoiceTime(@RequestBody RemoteClientVoiceUsedDto usedDto) {
        Integer res = functionOverlayService.updateVoiceTime(usedDto.getVoiceUsedTime(), usedDto.getUpdateTime(), usedDto.getFunctionOverlayId());
        return JsonResponseUtil.succ(res);
    }

}
