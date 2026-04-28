package com.swd.ljdw.device.controller;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.OnlineArchiveReq;
import com.swd.ljdw.device.entity.dto.mid.OnlineArchiveDto;
import com.swd.ljdw.device.entity.po.OnlineArchive;
import com.swd.ljdw.device.entity.pojo.vo.OnlineListVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.OnlineArchiveService;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Api(tags = "在线统计")
@RestController
@RequestMapping("/online/archive")
public class OnlineArchiveController extends AbstractController {

    @Autowired
    private OnlineArchiveService onlineArchiveService;
    @Autowired
    private AuthService authService;
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserService userService;

    /**
     * 在线量-列表
     *
     * @author saiuna
     * @date 2021-01-20 18:41:26
     */
//    @ApiOperation("在线量-列表")
//    @GetMapping("/list")
//    public JsonResult<List<OnlineArchive>> list(OnlineArchiveReq params) {
//		User user = getUser();
//        String lang = user.getLang();
//        Long reqUsrId = params.getUserId();
//        Long userId = user.getUserId();
//        if (reqUsrId != null && !user.getUserId().equals(reqUsrId)) {
//            if (params.getUserType() == null) {
//                return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
//            }
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), params.getUserType(), params.getUserId());
//            userId = reqUsrId;
//        }
//
//        List<OnlineArchive> list = new ArrayList<>();
//       if (StringUtil.isBlank(params.getStartTime()) || StringUtil.isBlank(params.getEndTime())) {
//           Integer onlineCount = treeService.getGroupAttr(userId, 24, true);
//           onlineCount = onlineCount == null ? 0 : onlineCount;
//           OnlineArchive onlineArchive = new OnlineArchive(null,userId, onlineCount, params.getNowDate(), ObjectTypeEnum.ORGANIZATION.getType());
//           list.add(onlineArchive);
//           return JsonResponseUtil.succ(list);
//        }
//
//        params.setUserId(userId);
//        Map map = JSON.parseObject(JSON.toJSONString(params), HashMap.class);
//        list = onlineArchiveService.getList(map);
//        return JsonResponseUtil.succ(list);
//    }

    /**
     * 在线统计-列表
     *
     * @date 2022-07-14 14:41:26
     */
    @ApiOperation(value = "在线统计-列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间, 格式：yyyy-MM-dd HH:mm:ss", dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间 格式：yyyy-MM-dd HH:mm:ss", dataType = "String"),
            @ApiImplicitParam(name = "includeSubFlag", value = "是否包含下级", dataType = "Boolean")
    })

    @GetMapping("/onLineList")
    @Deprecated
    public JsonResult<OnlineListVo> onLineList(@RequestParam String startTime, @RequestParam String endTime, @RequestParam Boolean includeSubFlag) {
        return JsonResponseUtil.succ(onlineArchiveService.onLineListObject(startTime, endTime, includeSubFlag));
    }
}
