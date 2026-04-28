package com.swd.ljdw.alarm.controller.fleet;

import com.swd.ljdw.alarm.controller.AbstractController;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.service.CarAlarmService;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息中心
 *
 * @author huangjd
 * @date 2024/7/5 9:36
 */
@Api(tags = "车队版获取未读消息")
@RestController
@RequestMapping("/fleet/userMsg")
public class FleetUserMsgController extends AbstractController {
    @Autowired
    private CarAlarmService carAlarmService;

    @ApiOperation("获取报警消息已读/未读状态")
    @GetMapping(value = "/getMsgStatus")
    public JsonResult getMsgStatus() {
        TokenUser user = getTokenUser();
        Map<String, Boolean> result = new HashMap<>(1);
        Map<String, Object> map = new HashMap<>(2);
        map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        map.put("fkId", user.getUserId());

        //查询最新一条的告警
        CarAlarm carAlarm = carAlarmService.getTop1UnRead(map);
        result.put("alarmMsg", carAlarm == null ? Boolean.FALSE : Boolean.TRUE);
        return JsonResponseUtil.succ(result);
    }
}
