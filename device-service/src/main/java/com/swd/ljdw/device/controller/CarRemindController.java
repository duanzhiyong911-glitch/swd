package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.DelCarRemindBatchReqDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.CarRemind;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author admin
 */
@Api(tags = "车辆提醒")
@RestController
@RequestMapping("/carRemind")
public class CarRemindController extends AbstractController {
    @Autowired
    CarRemindService carRemindService;
    @Autowired
    CarRemindMsgService carRemindMsgService;
    @Autowired
    UserService userService;
    @Autowired
    CarService carService;
    @Autowired
    private CarFuntionService carFuntionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    /**到期提醒的新增、修改，批量*/
    @ApiOperation("到期提醒的新增、修改，批量")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ownerUserId", value = "所有者用户id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "carReminds", value = "车辆提醒", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "pushRule", value = "推送规则", dataType = "String", dataTypeClass = String.class)
    })
//    @RequiresPermissions("device:remind:expire")
    @OperationLog(module = BusinessType.MESSAGE, action = OperationType.UPDATE)
    @RequestMapping(value = "/editCarRemindBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult editCarRemindBatch(Long ownerUserId, String carReminds, String pushRule) {
        List<CarRemind> reminds = new ArrayList<>();
        TokenUser user = getTokenUser();
        reminds = JSONObject.parseArray(carReminds, CarRemind.class);
        if(reminds!=null && reminds.size()>0) {
            for(CarRemind carRemind:reminds) {
                carRemind.checkField(carRemind);
            }
            Long carId = reminds.get(0).getCarId();
            CarDto car = carService.getByCarId(carId);
            UserDto ownerUser = userService.getByUserId(car.getEntId());

            if (ownerUser == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
            for(CarRemind carRemind:reminds) {
                carRemind.setFkId(ownerUser.getUserId());
                carRemind.setFkIdType(FkIdType.fromUserType(ownerUser.getUserType()));
            }
        }
        CarRemindPushRule carRemindPushRule = null;
        if (StringUtil.isNotBlank(pushRule)) {
            carRemindPushRule = JSONObject.parseObject(pushRule, CarRemindPushRule.class);
            // 版本校验
            List<RemoteValidCarVersionRespDto> invalidCars = carFuntionService.validCarVersion(
                    new RemoteValidCarVersionReqDto(Collections.singletonList(carRemindPushRule.getCarId()), 1019L));
            if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(carRemindPushRule.getCarId())) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            Assert.notNull(carRemindPushRule.getCarId(), DetailedErrorType.PARAM_IS_NULL);
            //Assert.notNull(carRemindPushRule.getEmailAddress(), "-106", "emailAddress can not be blank");
            String emailAddress = carRemindPushRule.getEmailAddress();
            if (StringUtil.isNotBlank(emailAddress)) {
                String[] split = emailAddress.split(";");
                for (String s : split) {
                    if (!ValidatorUtils.isEmail(s)) {
                        return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
                    }
                }
            }
            carRemindPushRule.setFkId(user.getUserId());
            carRemindPushRule.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        }
        carRemindService.editCarRemindBatch(reminds,carRemindPushRule);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "到期提醒的批量删除")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "carRemindIds", value = "车辆提醒ID", dataType = "String", dataTypeClass = String.class)
    })
    @OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
    @PostMapping(value = "/delCarRemindBatch")
    public JsonResult<Integer> delCarRemindBatch(@RequestBody DelCarRemindBatchReqDto dto) {
        Assert.notNull(dto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(dto.getCarRemindIds(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carRemindService.deleteByIdsBatch(dto.getCarRemindIds()));
    }

    @ApiOperation("")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "version", value = "版本", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/listRemindsByCarId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult listRemindsByCarId(Long carId, Integer version) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        if (version != null && version == 1) {
            JSONObject jsObject = carRemindService.listCarRemindByCarId(carId);
            return JsonResponseUtil.succ(jsObject);
        }
        List<CarRemind> carReminds = carRemindService.listByCarId(carId);
        if (carReminds == null) {
            carReminds = new ArrayList<>();
        }
        return JsonResponseUtil.succ(carReminds);
    }

    @ApiOperation(value = "分页查询到期提醒消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "rowCount", value = "每页数据行数", defaultValue = "20", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageNO", value = "页码", defaultValue = "1", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "readFlag", value = "已读标志", dataType = "Boolean", dataTypeClass = Boolean.class)
    })
    @RequestMapping(value = "/getRemindMsgByPage", method = {RequestMethod.GET, RequestMethod.POST})
    @RequiresPermissions("msg:remind:list")
    public JsonResult<List<CarRemindMsg>> getRemindMsgByPage(@RequestParam(defaultValue = "20") Integer rowCount, @RequestParam(defaultValue = "1") Integer pageNO, Boolean readFlag) {
        TokenUser user = getTokenUser();
        Integer userType = FkIdType.fromUserType(user.getUserType());
        Integer count = carRemindMsgService.getRemindMsgPageCount(user.getUserId(), userType, readFlag);
        List<CarRemindMsg> remindMsgs = new ArrayList<>(count + 1);
        if (count > 0) {
            remindMsgs = carRemindMsgService.getRemindMsgPage(user.getUserId(), userType, rowCount, pageNO, readFlag);
        }
        JsonResult<List<CarRemindMsg>> result = JsonResponseUtil.succ(remindMsgs);
        result.setTotal(count);
        return result;
    }

}
