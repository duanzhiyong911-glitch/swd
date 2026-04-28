package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionLevelService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelUpdateDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientTrackRangeVo;
import com.swd.ljdw.function.pack.service.FunctionLevelService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-功能等级")
@RestController
@RequestMapping(RemoteClientFunctionLevelService.PATH)
public class ClientFunctionLevelController implements RemoteClientFunctionLevelService {

    @Autowired
    private FunctionService functionService;
    @Autowired
    private FunctionLevelService functionLevelService;

    @Override
    @GetMapping("/getTrackUsedDay")
    public JsonResult<RemoteClientTrackRangeVo> getTrackUsedDay(@RequestParam("carId") Long carId) {
        ClientTrackRangeVo clientTrackRangeVo = functionService.getTrackUsedDay(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientTrackRangeVo, RemoteClientTrackRangeVo.class));
    }

    @Override
    @GetMapping("/getFuncParamByFuncCode")
    public JsonResult<List<RemoteClientFunctionLevelVo>> getFuncParamByFuncCode(@RequestParam("carId") Long carId, @RequestParam("funcId") Long funcId, @RequestParam("time") String time) {
        List<ClientFunctionLevel> clientFunctionLevels = functionLevelService.getFuncParamByFuncCode(carId, funcId, time);
        return JsonResponseUtil.succ(BeanUtil.copyToList(clientFunctionLevels, RemoteClientFunctionLevelVo.class));
    }

    @Override
    @PostMapping("/updateExpTime")
    public JsonResult<Void> updateExpTime(@RequestBody RemoteClientFunctionLevelUpdateDto updateDto) {
        functionLevelService.updateExpTime(updateDto.getId(), updateDto.getExpTime());
        return JsonResponseUtil.succ();
    }

}
