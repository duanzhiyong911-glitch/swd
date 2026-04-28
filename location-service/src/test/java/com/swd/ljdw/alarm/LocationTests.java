package com.swd.ljdw.alarm;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.CarMileageStaMore;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.SassFunction;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.MileageStatisticsTableHeaders;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.LocationApplication;
import com.swd.ljdw.location.constant.consumer.EhcacheConstant;
import com.swd.ljdw.location.consumer.service.EhcacheService;
import com.swd.ljdw.location.controller.PositionController;
import com.swd.ljdw.location.entity.dto.position.HistoricalTrackSegmentDTO;
import com.swd.ljdw.location.entity.dto.position.PositionTotalArchiveDateDTO;
import com.swd.ljdw.location.entity.fleet.*;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.mapper.loc.PositionArchiveDao;
import com.swd.ljdw.location.service.*;
import com.swd.ljdw.location.service.fleet.IFleetPositionService;
import com.swd.ljdw.location.service.mq.MQProducer;
import com.swd.ljdw.location.util.DateTimeUtil;
import net.sf.ehcache.CacheManager;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = LocationApplication.class)
@ActiveProfiles("test")
class LocationTests {

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private PositionService positionService;

    @Autowired
    private PositionController positionController;

    @Autowired
    private RemoteLanguageTransService remoteLanguageTransService;

    @Autowired
    private IFleetPositionService fleetPositionService;

    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private SassFunctionService sassFunctionService;

    @Autowired
    private PositionArchiveDao positionArchiveDao;

    @Autowired
    private PositionTotalArchiveService  positionTotalArchiveService;
    @Autowired
    private PositionArchiveService positionArchiveService;

    @Test
    void contextLoads() {
        List<String> imeisByTime = positionArchiveDao.getImeisByTime("2024-06-18 04:00:00", "2024-07-28 23:00:00");
        System.err.println(imeisByTime);
        List<SassFunction> functionConfig = sassFunctionService.getFunctionConfig("/position/queryHistory");

        String[] titles = {"Mileage Statistics", "Tabulation time", "Scope of statistics", "Vehicle name", "Total mileage"};
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, Arrays.asList(titles), "cn", MileageStatisticsTableHeaders.TRANS_CODE_LIST);
        System.err.println(translate);
        FleetHistoryPositionReq fleetHistoryPositionReq = new FleetHistoryPositionReq();
        fleetHistoryPositionReq.setCarId(110811L);
        fleetHistoryPositionReq.setMapType(1);
        fleetHistoryPositionReq.setRequestTime("2024-07-15 04:27:10");
        FleetHistoryPositionResp fleetHistoryPositionResp = fleetPositionService.queryHistoryPosition(fleetHistoryPositionReq);
        System.err.println(fleetHistoryPositionResp);

        String userStr = "{\n" +
                "        \"userType\": 1,\n" +
                "        \"userId\": 3,\n" +
                "        \"userName\": \"swd-saas-exper\",\n" +
                "        \"entId\": 3,\n" +
                "        \"entType\": 2,\n" +
                "        \"nickName\": \"斯沃德SaaS体验账号\",\n" +
                "        \"phone\": \"18813752739\",\n" +
                "        \"email\": \"\",\n" +
                "        \"address\": \"Center Park\",\n" +
                "        \"postcode\": \"1\",\n" +
                "        \"remark\": \"\",\n" +
                "        \"status\": 0,\n" +
                "        \"timeZone\": 28800,\n" +
                "        \"lang\": \"cn\",\n" +
                "        \"roleId\": 6,\n" +
                "        \"deptId\": 3,\n" +
                "        \"clientType\": 0,\n" +
                "        \"buzType\": 1,\n" +
                "        \"rootEntEmployee\": false,\n" +
                "        \"token\": \"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ7XCJ1c2VyVHlwZVwiOjEsXCJ1c2VySWRcIjozLFwidXNlck5hbWVcIjpcInN3ZC1zYWFzLWV4cGVyXCIsXCJwYXNzd29yZFwiOm51bGwsXCJlbnRJZFwiOjMsXCJlbnRUeXBlXCI6MixcIm5pY2tOYW1lXCI6XCLmlq_msoPlvrdTYWFT5L2T6aqM6LSm5Y-3XCIsXCJwaG9uZVwiOlwiMTg4MTM3NTI3MzlcIixcImxpbmtNYW5cIjpudWxsLFwiZW1haWxcIjpcIlwiLFwiYWRkcmVzc1wiOlwiQ2VudGVyIFBhcmtcIixcInBvc3Rjb2RlXCI6XCIxXCIsXCJpbWFnZVVybFwiOm51bGwsXCJyZW1hcmtcIjpcIlwiLFwic3RhdHVzXCI6MCxcInRpbWVab25lXCI6Mjg4MDAsXCJsYW5nXCI6XCJjblwiLFwicm9sZUlkXCI6NixcImRlcHRJZFwiOjMsXCJjbGllbnRUeXBlXCI6MCxcImJ1elR5cGVcIjoxLFwicm9vdEVudEVtcGxveWVlXCI6ZmFsc2UsXCJlbnRUeXBlQ29tbW9uUmVxXCI6e1wiZW50SWRcIjozLFwiZW50VHlwZVwiOjIsXCJkZXB0SWRcIjozLFwiZW1wbG95ZWVJZFwiOjN9fSIsImlzcyI6ImFkbWluIiwiaWF0IjoxNzIxMDExMjk3LCJleHAiOjE3MjE2MTYwOTd9.co-DTo18DamZRcN3DOoU1WZuuGoWiOu6oduwS9yCnEY\",\n" +
                "        \"mapStatus\": \"0\",\n" +
                "        \"entTypeCommonReq\": {\n" +
                "            \"entId\": 3,\n" +
                "            \"entType\": 2,\n" +
                "            \"deptId\": 3,\n" +
                "            \"employeeId\": 3\n" +
                "        }\n" +
                "    }";

        TokenUser user = JSON.parseObject(userStr, TokenUser.class);
        FleetDrivingStatisticsReq fleetSpeedAndMileageStatisticReq = new FleetDrivingStatisticsReq();
        fleetSpeedAndMileageStatisticReq.setCarId(110811L);
        fleetSpeedAndMileageStatisticReq.setStartTime("2024-07-01 00:00:00");
        fleetSpeedAndMileageStatisticReq.setEndTime("2024-08-01 00:00:00");
        Page<FleetDrivingStatisticsResp> pageRes = fleetPositionService.drivingStatisticsList(fleetSpeedAndMileageStatisticReq, user);

        FleetCarStatementDownloadReq req = new FleetCarStatementDownloadReq();
        req.setCarId(110811L);
        req.setStartTime("2024-07-01 00:00:00");
        req.setEndTime("2024-08-01 00:00:00");
        req.setTypes(Lists.newArrayList(1,0,5));
        fleetPositionService.statusStatisticsDownload(req, null, null, "cn");

        RemoteGetLanguageByCodeReqDto reqDto = new RemoteGetLanguageByCodeReqDto();
        reqDto.setLang("cn");
        reqDto.setCodes(Lists.newArrayList(40, 41, 42, 43));
        JsonResult<List<LanguageTransVo>> jsonResult = remoteLanguageTransService.getLanguageByCodes(reqDto);
        List<LanguageTransVo> voList = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS));
        System.err.println(voList);
        positionService.getOverSpeed(102693L, "2024-05-22 02:36:49", "2024-06-22 02:36:49", 20, 1, 1);
        JsonResult<List<StopDetail>> idlingDetail = positionController.getIdlingDetail(102693L,"2024-04-22 02:36:49","2024-05-23 02:36:49",null,null,null,null);
        System.err.println(idlingDetail);

        positionController.getOverSpeedDetailExport(null,110771L,"","",null, null,null,null,null);

        Long intervalTime = 3L;
        String timeSpans = "[{\"startTime\":\"2023-06-07 18:37:43\",\"endTime\":\"2023-07-07 18:37:43\"}]";
        List<CarMileageStaMore> staMoreList = JSONUtil.toList(timeSpans, CarMileageStaMore.class);
        if (staMoreList == null || staMoreList.isEmpty()) {
            return ;
        }
        //时间格式的校验
        for (CarMileageStaMore staMore : staMoreList) {
            DateTimeUtil.StringToDateTime(staMore.getStartTime());
            DateTimeUtil.StringToDateTime(staMore.getEndTime());
        }
        positionService.statisticDriveSapn(121161L, staMoreList, intervalTime);

        for(int i=0;i<10000;i++){
            Position position = new Position();
            position.setImei(String.valueOf(i));
            mqProducer.sendOrder(RocketMQConstant.TOPIC_INSERT_POSITION, JSON.toJSONString(position), position.getImei());
        }


    }

    @Resource
    @Qualifier("netCacheManager")
    private CacheManager ehcacheManager;

    @Autowired
    private EhcacheService ehcacheService;

    @Test
    void insertTDegin(){

        String imei = "777777770000005";

//        String key = RedisConstant.LOCATION_IMEI_POSITION+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LOCATION_LAST_POS;
//        Object obj = ehcacheService.get(key);
//        System.err.println(obj);
//        Cache lockCache = ehcacheManager.getCache(EhcacheConstant.LOCK_CACHE);
//        Element e = lockCache.putIfAbsent(new Element(imei, System.currentTimeMillis()));
//
//        OverSpeedStaResDto overSpeedStaResDto = positionService.getOverSpeed(102693L, "2024-04-22 02:36:49", "2024-05-22 02:36:49", 20, 1, 1);
////
//        System.err.println(overSpeedStaResDto);
        String str = "[\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:30:06.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.725538,\n" +
                "                    \"lat\" : 31.286727,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 235,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \":5,121\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=246;resex=132;t=29;t1=27;t2=29;t3=31;humidity=31;v=15416;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:30:06;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:32:49.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.726935,\n" +
                "                    \"lat\" : 31.286652,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 117,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \":5,121\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=194;resex=191;t=29;t1=27;t2=29;t3=31;humidity=32;v=17902;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:32:49;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:34:51.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.726972,\n" +
                "                    \"lat\" : 31.286625,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 122,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \":5,121\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=127;resex=201;t=29;t1=27;t2=29;t3=31;humidity=31;v=16261;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:34:51;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:36:57.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.727221,\n" +
                "                    \"lat\" : 31.286366,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 137,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \":5,125\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=243;resex=233;t=29;t1=27;t2=29;t3=31;humidity=30;v=15602;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:36:57;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:38:01.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.727402,\n" +
                "                    \"lat\" : 31.286149,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 155,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \":5,124\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=187;resex=247;t=29;t1=27;t2=29;t3=31;humidity=34;v=17229;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:38:01;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:40:02.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.72743,\n" +
                "                    \"lat\" : 31.286097,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 152,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \"\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=164;resex=220;t=29;t1=27;t2=29;t3=31;humidity=33;v=15336;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:40:02;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:42:10.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.727653,\n" +
                "                    \"lat\" : 31.28565,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 172,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \"\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=228;resex=230;t=29;t1=27;t2=29;t3=31;humidity=33;v=15995;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:42:10;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:43:11.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 120.727665,\n" +
                "                    \"lat\" : 31.285581,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 174,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \"\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 2,\n" +
                "                    \"statflag\" : 1,\n" +
                "                    \"exdata\" : \"power=50;terminalChargingStatus=0;ov=89;ob=99;ov1=99;ob1=99;res=218;resex=152;t=29;t1=27;t2=29;t3=31;humidity=34;v=15967;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:43:11;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:44:10.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 108.287458,\n" +
                "                    \"lat\" : 37.7336,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 95,\n" +
                "                    \"dir\" : 350,\n" +
                "                    \"status\" : \"\",\n" +
                "                    \"alarm\" : \"\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 22,\n" +
                "                    \"statflag\" : 0,\n" +
                "                    \"exdata\" : \"power=40;terminalChargingStatus=0;ov=50;ob=55;ov1=54;ob1=54;res=145;resex=210;t=-98;t1=-100;t2=-141;t3=-118;humidity=33;v=17613;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:44:10;\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"pointdt\" : \"2024-05-01T17:45:11.000Z\",\n" +
                "                    \"pointtype\" : 1,\n" +
                "                    \"lon\" : 108.287316,\n" +
                "                    \"lat\" : 37.734178,\n" +
                "                    \"altitude\" : 0,\n" +
                "                    \"speed\" : 0,\n" +
                "                    \"dir\" : 348,\n" +
                "                    \"status\" : \"5\",\n" +
                "                    \"alarm\" : \"\",\n" +
                "                    \"stoptime\" : 0,\n" +
                "                    \"signalmile\" : 65,\n" +
                "                    \"statflag\" : 0,\n" +
                "                    \"exdata\" : \"power=40;terminalChargingStatus=0;ov=50;ob=55;ov1=54;ob1=54;res=232;resex=152;t=-98;t1=-100;t2=-141;t3=-118;humidity=31;v=15335;s=1\",\n" +
                "                    \"remark\" : \"dt=2024-05-01 17:45:11;\"\n" +
                "            }\n" +
                "]";


        List<Position> positions = JSON.parseArray(str, Position.class);
        for (Position position : positions) {
            position.setImei("777777770000005");
        }
        positionService.insertBatch(positions);
        System.err.println(1);

    }

    @Test
    void location(){
        JsonResult<List<StopDetail>> stopDetail = positionController.getStopDetail(102693L,"2021-03-22 02:36:49", "2024-05-22 02:36:49", null,null,null,null,null);
        System.err.println(stopDetail);

        JsonResult<List<Position>> overSpeedDetail = positionController.getOverSpeedDetail(null, 102693L, "2022-11-22 02:36:49",
                "2022-12-22 02:36:49", 20, 1, null);
        System.err.println(overSpeedDetail);
    }

    public static void main(String[] args) {
        String utcNowTime = com.swd.ljdw.commons.util.DateTimeUtil.getUTCNowTime();
        System.out.println(utcNowTime);
        String time ="2024-04";
        Integer timeZoneSecond = 8*3600;
       String startTime = com.swd.ljdw.commons.util.DateTimeUtil.convertLocalTimeToUTC0(time + "-01 00:00:00", timeZoneSecond);
        String endTime = com.swd.ljdw.commons.util.DateTimeUtil.getLastDayOfMonth(time);
        endTime = com.swd.ljdw.commons.util.DateTimeUtil.convertLocalTimeToUTC0(endTime + " 23:59:59", timeZoneSecond);
        System.out.println(startTime);
        System.out.println(endTime);


        startTime = time + "-01 00:00:00";
        endTime = com.swd.ljdw.commons.util.DateTimeUtil.getLastDayOfMonth(time);
        endTime = endTime + " 23:59:59";
        System.out.println(startTime);
        System.out.println(endTime);
    }

    @Test
    public void test(){
        String time ="2025-04";
        List<String> imeis =new ArrayList<>();
        imeis.add("521000000042160");
        String startTime;
        String endTime;
        startTime = time + "-01 00:00:00";
        endTime = DateTimeUtil.getLastDayOfMonth(time);
        endTime = endTime + " 23:59:59";
        List<PositionArchive> positionArchiveList = positionArchiveService.getByImeis(startTime, endTime, imeis);
        Map<String, List<PositionArchive>> dailyGroups = positionArchiveList.stream()
                .collect(Collectors.groupingBy(
                        position -> {
                            LocalDateTime dateTime = LocalDateTime.parse(position.getCreateTime(),
                                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                        }
                ));
        List<HistoricalTrackSegmentDTO> result = new ArrayList<>();
        dailyGroups.forEach((day, positions) -> {
            HistoricalTrackSegmentDTO dto = new HistoricalTrackSegmentDTO();
            dto.setDayTime(day);
            double totalMileage = positions.stream()
                    .mapToDouble(PositionArchive::getMileages)
                    .sum();
            dto.setDayMileage((int) Math.round(totalMileage));
            result.add(dto);
        });
        System.out.println(result);

    }

}
