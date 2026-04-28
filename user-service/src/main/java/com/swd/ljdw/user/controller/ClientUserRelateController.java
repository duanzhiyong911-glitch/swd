package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteClientUserRelateService;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListDto;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteUserIdListDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.service.ClientUserRelateService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-用户关联")
@RestController
@RequestMapping(RemoteClientUserRelateService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ClientUserRelateController extends AbstractController implements RemoteClientUserRelateService {

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Override
    @GetMapping("/selectByCarId")
    public JsonResult<RemoteClientUserRelateVo> selectByCarId(@RequestParam("carId") Long carId) {
        ClientUserRelate clientUserRelate = clientUserRelateService.selectByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientUserRelate, RemoteClientUserRelateVo.class));
    }

    @Override
    @GetMapping("/selectUserIdByDeviceId")
    public JsonResult<RemoteClientUserRelateVo> selectUserIdByDeviceId(@RequestParam("deviceId") Long deviceId) {
        ClientUserRelate clientUserRelate = clientUserRelateService.selectUserIdByDeviceId(deviceId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientUserRelate, RemoteClientUserRelateVo.class));
    }

    @Override
    @GetMapping("/selectAllRelateIdByUserId")
    public JsonResult<RemoteRelateIdListVo> selectAllRelateIdByUserId(@RequestParam("userId") Long userId) {
        List<Long> list = clientUserRelateService.selectAllRelateIdByUserId(userId);
        return JsonResponseUtil.succ(new RemoteRelateIdListVo(list));
    }

    @Override
    @PostMapping("/updateEffectiveness")
    public JsonResult<Integer> updateEffectiveness(@RequestBody RemoteRelateIdListDto remoteRelateIdListDto) {
        int i = clientUserRelateService.updateEffectiveness(remoteRelateIdListDto);
        return JsonResponseUtil.succ(i);
    }

    @Override
    @GetMapping("/selectByUserIdAndTargetUserId")
    public JsonResult<RemoteClientUserRelateVo> selectByUserIdAndTargetUserId(@RequestParam("userId") Long userId, @RequestParam("targetUserId") Long targetUserId) {
        ClientUserRelate clientUserRelate = clientUserRelateService.selectByUserIdAndTargetUserId(userId, targetUserId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientUserRelate, RemoteClientUserRelateVo.class));
    }

    @Override
    @PostMapping("/selectFriendRelate")
    public JsonResult<List<RemoteClientUserRelateVo>> selectFriendRelate(@RequestBody RemoteUserIdListDto remoteUserIdListDto) {
        List<ClientUserRelate> poList = clientUserRelateService.selectFriendRelate(remoteUserIdListDto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(poList, RemoteClientUserRelateVo.class));
    }

    @Override
    @GetMapping("/getEffectiveRelate")
    public JsonResult<List<RemoteClientUserRelateVo>> getEffectiveRelate() {
        List<ClientUserRelate> list = clientUserRelateService.getEffectiveRelate();
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteClientUserRelateVo.class));
    }

    @Override
    @GetMapping("/getByUserId")
    public JsonResult<List<RemoteClientUserRelateVo>> getByUserId(@RequestParam("userId") Long userId) {
        List<ClientUserRelate> list = clientUserRelateService.getByUerId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteClientUserRelateVo.class));
    }

    @Override
    @GetMapping("/selectByUserIdAndDeviceId")
    public JsonResult<RemoteClientUserRelateVo> selectByUserIdAndDeviceId(@RequestParam("userId") Long userId, @RequestParam("deviceId") Long deviceId) {
        ClientUserRelate clientUserRelate = clientUserRelateService.selectByUserIdAndDeviceId(userId, deviceId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientUserRelate, RemoteClientUserRelateVo.class));
    }

}
