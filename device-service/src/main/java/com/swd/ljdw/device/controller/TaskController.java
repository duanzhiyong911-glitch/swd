package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.device.RemoteTaskService;
import com.swd.ljdw.api.pojo.device.RemoteTask;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.PackVersionEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.TaskDeleteDto;
import com.swd.ljdw.device.entity.dto.TaskReExecuteDto;
import com.swd.ljdw.device.entity.pojo.Task;
import com.swd.ljdw.device.entity.pojo.TaskReq;
import com.swd.ljdw.device.entity.pojo.query.PunchRecordReq;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.TaskService;
import com.swd.ljdw.device.util.CarBusinessUtil;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 自定义任务
 */
@Api(tags = "自定义任务")
@RestController
@RequestMapping(RemoteTaskService.PATH)
public class TaskController extends AbstractController implements RemoteTaskService {
    @Autowired
    private TaskService taskService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;
    @Autowired
    private EnterpriseService enterpriseService;

    /**
     * 列表
     */
    @ApiOperation("新增数据导出任务")
    @GetMapping("/list")
    public JsonResult list(TaskReq req){
        TokenUser user = getTokenUser();
        req.setUserId(user.getEntId());
        if (req.getEntName() != null) {
            req.setEntName(req.getEntName().trim());
        }
        // 轨迹回放导出需要
        if (req.getBusinessType() != null && req.getBusinessType() == 3) {
            //0425修改逻辑：轨迹报表异步导出任务与用户id关联，查询使用用户id
            req.setUserId(user.getUserId());
        }
        Integer count = taskService.getListCount(req);
        List<Task> list = null;
        if (count > 0){
            list = taskService.getList(req);
        }
        return JsonResponseUtil.succ(list, count, req);
    }

    /**
     * 详情
     */
    @ApiOperation(value = "获取任务详情", notes = "根据任务ID获取任务详情")
    @ApiImplicitParam(name = "taskId", value = "任务ID", required = true, dataType = "Long", paramType = "query")
    @GetMapping("/info")
    public JsonResult info(@RequestParam("taskId") Long taskId){
		Task entity = taskService.selectById(taskId);
        return JsonResponseUtil.succ(entity);
    }


    @ApiOperation(value = "保存任务", notes = "保存任务")
    @ApiImplicitParam(name = "task", value = "任务对象", dataType = "Task", required = true)
    @PostMapping("/save")
    @CommonRepeatRequestChecker
    public JsonResult save(@RequestBody Task task) {
        if (task.getBusinessType() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        TokenUser user = getTokenUser();
        if (isSingleDeviceAndBaseVersion(user)) {
            throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
        }
        setUserPerfence(user);
        task.setTargetEntId(Optional.ofNullable(task.getTargetEntId()).orElse(user.getEntId()));
        task.setSubflag(Optional.ofNullable(task.getSubflag()).orElse(Boolean.TRUE));
        String name = user.getNickName();
        task.setEntId(user.getEntId());
        task.setLang(user.getLang());
        task.setMileagePerfence(user.getMileageUnit().equals(MileageConstant.PREFENCE_KM) ? MileageConstant.KILOMETRE : MileageConstant.MILE);
        task.setTimeZoneSecond(user.getTimeZone());
        task.setTimeScale(user.getTimeScale());
        Integer businessType = task.getBusinessType();
        if (businessType == 1) {
            handleCustomDParams(task);
        } else if (businessType == 2) {
            handlePunchParams(task);
        } else {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        EnterpriseDto targetEnt = enterpriseService.getEnterpriseById(task.getTargetEntId());
        if (targetEnt == null) {
            throw new BaseException(ErrorTranslateCode.USER_NO_EXIST);
        }
        // 管理员禁止导出包含下级
        if (task.getSubflag() && Objects.equals(targetEnt.getEntType(), EntType.DISTRIBUTOR.getBuzType()) && targetEnt.getParentId() == -1) {
            throw new BaseException(ErrorTranslateCode.ADMIN_ACCOUNT_CANNOT_INCLUDE_SUB);
        }
        if (!user.getEntId().equals(task.getTargetEntId())) {
            name = targetEnt.getEntName();
        }
        task.setEntName(name);
        if (task.getSubflag() == null) {
            task.setSubflag(Boolean.TRUE);
        }
        //仅支持导出3000台设备
        Map<String, Object> params = taskService.getQueryParams(task, targetEnt);
        Integer count = carService.getCountByMap(params);
        if (count > 3000) {
            throw new BaseException(ErrorTranslateCode.ONLY_3000_DEVICES_CAN_BE_EXPORTED);
        }
        taskService.handleTask(task);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "处理任务", notes = "处理任务")
    @ApiImplicitParam(name = "task", value = "任务对象", dataType = "Task", required = true)
    @PostMapping("/handleTask")
    public JsonResult<Void> handleTask(@RequestBody RemoteTask remoteTask) {
        taskService.handleTask(BeanUtil.copyProperties(remoteTask, Task.class));
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<RemoteTask> getById(Long taskId) {
        Task task = taskService.selectById(taskId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(task, RemoteTask.class));
    }

    /**校验 打卡统计 导出参数*/
    private void handlePunchParams(Task task) {
        String params = task.getBaseParams();
        if (StringUtil.isBlank(params)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        PunchRecordReq req = JSONObject.parseObject(params, PunchRecordReq.class);
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());

        if (req.getTargetUserId() != null) {
            task.setTargetEntId(task.getTargetEntId());
        } else {
            req.setTargetUserId(task.getEntId());
        }
        Integer machineTypeCount = carService.getMachineTypeCount(CarConstant.PUNCH_TYPES, req.getTargetUserId(),
                UserConstant.ACCOUNT_AGENT, Boolean.TRUE, req.getSubFlag(), req.getGroupId());
        if (machineTypeCount == 0) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        task.setSubflag(req.getSubFlag() == null ? Boolean.FALSE : Boolean.TRUE);
    }


    /**校验自定义任务导出参数*/
    private void handleCustomDParams(Task task) {
        if (task.getExportType() == null || task.getExportType() < 1 || task.getExportType() > 2) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        if (task.getExportType()  == 2) {
            List<Long> baseParamIds = ListUtils.getNonRepeatLongList(task.getBaseParams());
            Assert.notEmptyCollect(baseParamIds, DetailedErrorType.PARAM_IS_NULL);

            Collections.sort(baseParamIds);
            if (baseParamIds.get(0) < 0 || baseParamIds.get(baseParamIds.size() - 1) > CarBusinessUtil.getTaskBaseInfoParams().size() - 1) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            if (baseParamIds.get(0) != 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }

            List<Long> stateParamIds = ListUtils.getNonRepeatLongList(task.getStateParams());
            if (CollectionUtils.isNotEmpty(stateParamIds)) {
                Collections.sort(stateParamIds);
                if (stateParamIds.get(0) < 0 || stateParamIds.get(stateParamIds.size() - 1) > CarBusinessUtil.getTaskCarStateParams().size() - 1) {
                    throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
                }
            }
        }
    }

    /**
     * 修改
     */
    @ApiOperation(value = "重新执行任务", notes = "根据任务ID重新执行任务")
    @ApiImplicitParam(name = "taskId", value = "任务ID", dataType = "Long", paramType = "query")
    @PostMapping("/reExecute")
    public JsonResult reExecute(@RequestBody TaskReExecuteDto reExecuteDto) {
        TokenUser user = getTokenUser();
		taskService.reExecute(user, reExecuteDto.getTaskId());
        return JsonResponseUtil.succ();
    }

    /**
     * 批量删除， ids 以逗号隔开
     */
    @ApiOperation("批量删除任务")
    @ApiImplicitParam(name = "ids", value = "任务编号，以逗号隔开 ，总数不得超过500", required = true)
    @PostMapping("/deleteByIds")
    public JsonResult deleteByIds(@RequestBody TaskDeleteDto deleteDto) {
        TokenUser user = getTokenUser();
        taskService.deleteBatch(deleteDto.getIds(), user.getEntId());
        return JsonResponseUtil.succ();
    }

    /**
    * 全部删除
    */
    @ApiOperation(value = "删除所有任务", notes = "删除所有任务")
    @ApiImplicitParam(name = "readFlag", value = "是否只删除已读消息", dataType = "Boolean", paramType = "query")
    @PostMapping("/deleteAll")
    public JsonResult deleteAll() {
        TokenUser user = getTokenUser();
        taskService.deleteAll(user.getEntId());
        return JsonResponseUtil.succ();
    }

    /**
     * 判断是否是单设备用户并且是基础版
     */
    private boolean isSingleDeviceAndBaseVersion(TokenUser user) {
        if (UserUtils.singleDevice(user)) {
            CarDto car = carService.getByCarId(user.getUserId());
            return PackVersionEnum.BASIC.getId().equals(car.getPackVersion());
        }
        return false;
    }

}
