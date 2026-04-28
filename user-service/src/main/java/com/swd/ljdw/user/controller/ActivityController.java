package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.req.ActivityUserReq;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.query.ActicityReq;
import com.swd.ljdw.user.entity.pojo.query.ProclamatReq;
import com.swd.ljdw.user.entity.pojo.query.ReadReq;
import com.swd.ljdw.user.entity.pojo.vo.ActivityVo;
import com.swd.ljdw.user.entity.vo.ActivityDeleteDto;
import com.swd.ljdw.user.entity.vo.ActivityPublishDto;
import com.swd.ljdw.user.entity.vo.ActivityUserVo;
import com.swd.ljdw.user.service.ActivityRelationService;
import com.swd.ljdw.user.service.ActivityService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.util.ListUtils;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 活动公告
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
@Api(tags = "活动公告")
@RestController
@RequestMapping("/activity")
public class ActivityController extends AbstractController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityRelationService activityRelationService;

    @Autowired
    private EmployeeService employeeService;

    /**
     * 列表
     */
    @ApiOperation(value = "获取活动列表")
    @ApiImplicitParam(name = "req", value = "查询参数", dataType = "ProclamatReq")
    @GetMapping("/manager/list")
    public JsonResult<List<Activity>> list(ProclamatReq req) {
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        Integer count;
        List<Activity> list = new ArrayList<>();
        if(req.getUserId()==null){
             count= activityService.getListCount(map);
            if (count > 0) {
                list = activityService.getList(map);
            }
        } else {
            List<Employee> employeeList = employeeService.getSupperAdminOfEnt(Sets.newHashSet(req.getUserId()));
            map.put("userId", employeeList.get(0).getEmployeeId());
            count = activityService.getListCountSearch(map);
            if (count > 0) {
                list = activityService.getListSearch(map);
            }
        }
        return JsonResponseUtil.succ(list, count, req);
    }


    /**
     * 详情信息
     */
    @ApiOperation(value = "获取活动详情")
    @ApiImplicitParam(name = "activityId", value = "活动编号", required = true)
    @GetMapping("/info")
    //    @RequiresPermissions("proclamat:info")
    public JsonResult<Activity> info(@RequestParam("activityId") Long activityId) {
        Activity entity = activityService.selectById(activityId);
        return JsonResponseUtil.succ(entity);
    }
    /**
     * 详情信息页面加载客户列表
     */
    @ApiOperation(value = "详情信息页面加载客户列表")
    @ApiImplicitParam(name = "activityId", value = "活动ID")
    @GetMapping("/getUserById")
    public JsonResult<List<User>> getAllUserByactivityId(@RequestParam("activityId") Long activityId) {
        List<User> userList=activityService.selectUserByActivityIdNoPage(activityId);
        return JsonResponseUtil.succ(userList);
    }



    /**
     * 添加活动
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "添加活动/添加并发布活动")
    @ApiImplicitParam(name = "activityVo", value = "活动对象", required = true, dataType = "ActivityVo")
    @PostMapping("/addActivity")
    public JsonResult<Void> save(@RequestBody ActivityVo activityVo) {
        TokenUser user = getTokenUser();
        Activity activity = activityVo.getActivity();
        List<Long> entIds = activityVo.getEntIds();
        if (activity == null || CollectionUtils.isEmpty(entIds)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.isNotBank(activity.getLang(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(activity.getContent(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(activity.getTitle(), DetailedErrorType.PARAM_IS_NULL);
        activity.setUserId(user.getUserId());
        activity.setUserName(user.getUserName());
        //活动公告
        activityService.insert(activity);
        activityRelationService.addActivity(activity.getActivityId(), activity.getTitle(), entIds);
        activityService.push(activity);
        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "编辑活动/编辑并发布活动")
    @ApiImplicitParam(name = "activityVo", value = "活动信息", required = true, dataType = "ActivityVo")
    @PutMapping(value = "/update")
    public JsonResult update(@RequestBody ActivityVo activityVo) {
        Activity activity = activityVo.getActivity();
        if (activity == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (activity.getActivityId() == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        activityService.update(activity, activityVo.getEntIds());
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "发布活动公告")
    @PostMapping(value = "/publish")
    public JsonResult<Void> publish(@RequestBody ActivityPublishDto publishDto) {
        if (publishDto.getActivityId() == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        activityService.publish(publishDto.getActivityId());
        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "批量删除活动接口（admin）")
    @ApiImplicitParam(name = "proclamatIds", value = "活动编号数组")
    @PostMapping("/delete")
    public JsonResult delete(@RequestBody ActivityDeleteDto deleteDto) {
        Assert.isNotBank(deleteDto.getActivityIds(), DetailedErrorType.PARAM_IS_NULL);
        List<Long> activityIdList = ListUtils.getNonRepeatLongList(deleteDto.getActivityIds());
        activityService.removeByIds(activityIdList);
        return JsonResponseUtil.succ();
    }

    /**
     * 查询活动公告客户列表
     */
    @ApiOperation(value = "查询活动公告客户列表")
    @ApiImplicitParam(name = "req", value = "活动公告请求参数")
    @GetMapping("/userList")
    public JsonResult<List<ActivityUserVo>> activityCustomerList(ActicityReq req) {
        Long activityId=req.getActivityId();
        if (activityId==null){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        Integer count = activityService.getUserCountByActivityId(map);
        List<ActivityUserVo> list = new ArrayList<>(count + 1);
        if (count > 0) {
            //分页查询
            list = activityService.selectUserByActivityId(map);
        }
        return JsonResponseUtil.succ(list,count,req);
    }

    /**
     * 解除活动客户关联关系
     */
    @ApiOperation(value = "解除活动客户关联关系")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "activityId", value = "活动ID", required = true),
            @ApiImplicitParam(name = "userIds", value = "用户ID列表，以逗号分隔", required = true)
    })
    @DeleteMapping("/unBind")
    public JsonResult<Void> deleteActivityCustomer(Long activityId, String entIds) {
        List<Long> entIdList= StringUtil.getLongList(entIds);
        if(CollectionUtils.isEmpty(entIdList)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        activityRelationService.deleteByActivityId(activityId,entIdList);
        return JsonResponseUtil.succ();
    }


    /**---------------------------------------------------------公告-用户---------------------------------------------------*/

    /**
     * 列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "根据用户获取活动列表")
    @ApiImplicitParam(name = "req", value = "读取信息请求参数")
    @GetMapping("/user/list")
    public JsonResult<List<Activity>> getByUserList(ReadReq req) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        if (StringUtil.isBlank(req.getLang())) {
            req.setLang(lang);
        }
        req.setUserId(user.getUserId());
        req.setUserType(user.getUserType());
        HashMap map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        map.put("fkId", user.getUserId());
        map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        Integer count = activityRelationService.getListCount(map);
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), count, req);
        }
        List<Activity> list = activityRelationService.getList(map);
        return JsonResponseUtil.succ(list, count, req);
    }

    /**
     * 获取未读数量
     * @return
     */
    @ApiOperation("获取未读的活动消息数量（用户）")
    @GetMapping("/user/unReadCount")
    public JsonResult<Integer> getUnReadCount() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(activityRelationService.getUnReadCount(user.getUserId(), user.getUserType()));
    }

    /**
     * 单个已读
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "标记单个已读（用户）")
    @ApiImplicitParam(name = "activityIds", value = "活动编号，以逗号隔开，限制1000内")
    @PostMapping("/updateRead")
    public JsonResult<Void> updateRead(@RequestBody ActivityUserReq req) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(req.getActivityIds(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        List<Long> activityIdList = ListUtils.getNonRepeatLongList(req.getActivityIds());
        activityRelationService.updateRead(getUserId(), activityIdList);
        return JsonResponseUtil.succ();
    }

    /**
     * 全部已读
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "标记全部活动已读")
    @PostMapping("/updateReadAll")
    public JsonResult<Void> updateReadAll(){
        TokenUser user = getTokenUser();
        activityRelationService.updateReadAll(new ActivityRelation(user.getUserId(), FkIdType.fromUserType(user.getUserType())));
        return JsonResponseUtil.succ();
    }


    /**
     * 用户删除活动（解除关联）限制10000
     */
    @PostMapping("/user/delete")
    @ApiImplicitParam(name = "activityIds", value = "活动ID列表，以逗号分隔", required = true)
    public JsonResult<Void> deleteBatchByUser(@RequestBody ActivityUserReq req) {
        Assert.isNotBank(req.getActivityIds(), DetailedErrorType.PARAM_IS_NULL);
        List<Long> activityIdList = ListUtils.getNonRepeatLongList(req.getActivityIds());
        activityRelationService.deleteBatchByUser(getUserId(), activityIdList);
        return JsonResponseUtil.succ();
    }
}
