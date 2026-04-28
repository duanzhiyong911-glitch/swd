package com.swd.ljdw.location.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.location.RemoteClientExpirePositionService;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.po.ClientExpirePosition;
import com.swd.ljdw.location.service.ClientExpirePositionService;
import com.swd.ljdw.location.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-过期位置")
@RestController
@RequestMapping(RemoteClientExpirePositionService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ClientExpirePositionController extends AbstractController implements RemoteClientExpirePositionService {

    @Autowired
    private ClientExpirePositionService clientExpirePositionService;

    @Override
    @PostMapping("/insertExpirePos")
    public JsonResult<Void> insertExpirePos(RemoteClientExpirePositionDto remoteClientExpirePositionDto) {
        ClientExpirePosition clientExpirePosition = BeanUtil.copyToEntity(remoteClientExpirePositionDto, ClientExpirePosition.class);
        clientExpirePositionService.save(clientExpirePosition);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/deleteExpirePos")
    public JsonResult<Void> deleteExpirePos(@RequestBody List<Long> userRelateIds) {
        LambdaQueryWrapper<ClientExpirePosition> updateExpirePosition = Wrappers.lambdaQuery(ClientExpirePosition.class);
        updateExpirePosition.in(ClientExpirePosition::getUserRelateId, userRelateIds);
        clientExpirePositionService.removeById(updateExpirePosition);
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getPosition")
    public JsonResult<RemoteClientExpirePositionVo> getPosition(@RequestParam("userId") Long userId, @RequestParam("targetUserId") Long targetUserId) {
        ClientExpirePosition position = clientExpirePositionService.getPosition(userId, targetUserId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(position, RemoteClientExpirePositionVo.class));
    }

    @Override
    @GetMapping("/selectByRelateId")
    public JsonResult<RemoteClientExpirePositionVo> selectByRelateId(@RequestParam("userRelateId") Long userRelateId) {
        ClientExpirePosition position = clientExpirePositionService.selectByRelateId(userRelateId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(position, RemoteClientExpirePositionVo.class));
    }

}
