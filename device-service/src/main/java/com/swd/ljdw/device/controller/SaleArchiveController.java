package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.pojo.CarAnalysis;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.SaleArchiveVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaleArchiveService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */

@Api(tags = "销售档案")
@RestController
@RequestMapping("/sale/archive")
public class SaleArchiveController extends AbstractController {
    @Autowired
    private SaleArchiveService saleArchiveService;

    @Autowired
    private UserService userService;

    @Autowired
    private RedisService redisService;
    /**
     * 销售排行榜
     * @author saiuna
     * @date 2021-01-20 18:41:26
     */
    @ApiOperation("获取指定时间范围的销售排行榜")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "rank", value = "排行数， 默认10", required = false, dataType = "int"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "String")
    })
    @GetMapping("/rank")
    public JsonResult<List<SaleArchiveVo>> list(Integer rank, @RequestParam String startTime, @RequestParam String endTime) throws ExecutionException, InterruptedException {
        TokenUser user = getTokenUser();
        rank = rank == null ? 10 : rank;
        Long entId = user.getEntId();
        String redisKey = RedisConstant.getLeaderBoardSaleArchive(entId, startTime, rank);
        String cache = redisService.get(redisKey);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(cache)) {
            return JsonResponseUtil.succ(JSON.parseArray(cache, SaleArchiveVo.class));
        }
        //统计直属下级的设备排行版
        List<Long> subEntId = userService.queryChildrenIdList(entId, Boolean.FALSE);
        List<SaleArchiveVo> saleArchives = saleArchiveService.getRankByUserIds(subEntId, startTime, endTime, rank);
        redisService.add(redisKey, JSON.toJSONString(saleArchives), 60 * 60 * 24);
        return JsonResponseUtil.succ(saleArchives);
    }

    @ApiOperation("首页-设备统计")
    @GetMapping("/monthView")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间 格式：yyyy-MM-dd HH:mm:ss", required = true),
            @ApiImplicitParam(name = "endTime", value = "结束时间 格式：yyyy-MM-dd HH:mm:ss", required = true),
            @ApiImplicitParam(name = "includeSubFlag", value = "是否包含下级", required = true),
    })
    public JsonResult<List<SaleArchive>> list(@RequestParam String startTime, @RequestParam String endTime, @RequestParam Boolean includeSubFlag) {
        return JsonResponseUtil.succ(saleArchiveService.list(startTime, endTime, includeSubFlag));
    }


    /**
     * 客户统计
     * @Date: 2022/7/8  9:22
     */
    @ApiOperation(value = "客户统计", notes = "根据时间范围查询设备分析信息")
    @ApiImplicitParam(name = "CommonBaseReq", value = "基础请求参数")
    @PostMapping("/showCustomerStatisticsView")
    public JsonResult<List<SaleArchive>> showCustomerStatisticsView(@RequestBody CommonBaseReq req){
        return JsonResponseUtil.succ(saleArchiveService.showCustomerStatisticsView(req));
    }
    /**
     * 统计
     * @Date: 2022/7/6  10:22
     */
    @ApiOperation(value = "车辆统计")
    @ApiImplicitParam(name = "CommonBaseReq", value = "基础请求参数")
    @GetMapping("/analysisView")
//   @RequiresPermissions("salearchive:list")
    public JsonResult analysisView(CommonBaseReq req) throws ParseException {
        User user = getUser();
        if (StringUtil.isBlank(req.getStartTime()) || StringUtil.isBlank(req.getEndTime())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        //UTC0时间转换为客户本地时间
        req.setStartTime(DateTimeUtil.converUtC0ToLoaclTime(req.getStartTime(),user.getTimeZoneSecond()));
        req.setEndTime(DateTimeUtil.converUtC0ToLoaclTime(req.getEndTime(),user.getTimeZoneSecond()));
        List<String> timeList=DateTimeUtil.getMonthBetweenDate(req.getStartTime(),req.getEndTime());
        /**前端要求，没有数据的月份，要返回月份日期，并且返回0*/
        List<CarAnalysis> list=new ArrayList<>();
        if (timeList.size() > 0) {
            for (String time : timeList) {
                SimpleDateFormat sDay2 = new SimpleDateFormat("yyyyMM");
                String yyyyMm=sDay2.format(DateTimeUtil.StringToDateTimeYYYYMM(time));
                String analysis=redisService.get(String.format("%s%s", RedisConstant.ANALYSIS_USER, user.getUserId()),yyyyMm);
                if (StringUtils.isEmpty(analysis)) {
                    CarAnalysis carAnalysis=new CarAnalysis();
                    carAnalysis.setCreateTime(time);
                    carAnalysis.setActiveCount(0);
                    carAnalysis.setImportCount(0);
                    carAnalysis.setRenewCount(0);
                    carAnalysis.setUserId(user.getUserId());
                    list.add(carAnalysis);
                }else{
                    CarAnalysis carAnalysis= JSONObject.parseObject(analysis,CarAnalysis.class);
                    list.add(carAnalysis);
                }
            }
        }
        return JsonResponseUtil.succ(list);
    }





}
