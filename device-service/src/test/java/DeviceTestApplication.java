import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.constant.ClientType;
import com.swd.ljdw.device.controller.*;
import com.swd.ljdw.device.elasticjob.CalcGenerateCarClusterJob;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.GetOrderConfigResDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import com.swd.ljdw.device.entity.pojo.vo.OrderTypeVo;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.MachineTypeDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.fleet.IFleetCarService;
import com.swd.ljdw.device.service.impl.CarServiceImpl;
import com.swd.ljdw.device.service.impl.CarStatusServiceImpl;
import com.swd.ljdw.device.service.impl.MachineTypeServiceImpl;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/8
 */
@Slf4j
@SpringBootTest(classes = DeviceApplication.class)
class DeviceTestApplication {

    @Autowired
    private CarServiceImpl carService;
    @Autowired
    private AccStaController accStaController;
    @Autowired
    private StructureController structureController;
    @Autowired
    private CarStatusStaController carStatusStaController;
    @Autowired
    private CarStatusServiceImpl carStatusService;
    @Autowired
    private StructureService structureService;
    @Autowired
    private SearchService searchService;

    @Autowired
    private RedisService redisService;
    @Autowired
    private IFleetCarService fleetCarService;
    @Autowired
    private MachineTypeServiceImpl machineTypeService;
    @Autowired
    private MachineTypeDao machineTypeDao;
    @Autowired
    private CarDao carDao;

    @Autowired
    private LastPositionService lastPositionService;
    @Autowired
    private CarManagerService carManagerService;
    @Autowired
    private CarController carController;
    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private OrderLogController orderLogController;

    @Test
    public void compose() throws Exception {
        JsonResult<List<OrderLogDto>> byCarIdPage = orderLogController.getByCarIdPage(1876546806515499008L, 15, 1);

        HashMap<String, PositionDto> positionHashMap = Maps.newHashMap();
        PositionDto positionDto = new PositionDto();
        // 000000000000001	2022-09-12 08:15:20	2022-08-29 11:30:06	1	114.3401	23.012583	0		0	9	0:3:5:7		power=33;s=1	dt=2022-08-29 11:30:06;		4
        positionDto.setImei("000000000000001");
        positionDto.setDataDt("2022-09-12 08:15:20");
        positionDto.setPointDt("2022-08-29 11:30:06");
        positionDto.setPointType(1);
        positionDto.setLon(114.3401d);
        positionDto.setLat(23.012583d);
        positionDto.setAltitude(0);
        positionDto.setStopDt("2018-03-29 08:47:36");
        positionDto.setSpeed(0);
        positionDto.setDir(9);
        positionDto.setStatus("0:3:5:7");
        positionDto.setAlarm(":32");
        positionDto.setExData("power=33;s=1");
        positionDto.setRemark("dt=2022-08-29 11:30:06;");
        positionDto.setOnline(4);
        positionHashMap.put("000000000000001", positionDto);
        lastPositionService.insertBatch(positionHashMap);



        String reqStr = "{\n" +
                "    \"objectType\": 3,\n" +
                "    \"subFlag\": false,\n" +
                "    \"mapType\": \"1\",\n" +
                "    \"objectId\": \"1854770816982450176\",\n" +
                "    \"groupIds\": [\n" +
                "        \"0\"\n" +
                "    ]\n" +
                "}";
        RemoteGetCarGroupReqDto reqDto = JSON.parseObject(reqStr, RemoteGetCarGroupReqDto.class);
        List<CarGroupDto> carGroupAndStatus = structureService.doGetCarGroupAndStatusV2(reqDto);
        System.err.println(carGroupAndStatus);
    }

    public static void main(String[] args) throws Exception {
        Claims claims = JwtUtil.parseJWT("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ7XCJ1c2VyVHlwZVwiOjIsXCJ1c2VySWRcIjoxODU0NzcwODE2OTgyNDUwMTc2LFwidXNlck5hbWVcIjpcIjUyMTAwMDAwMDAxMTA4MFwiLFwicGFzc3dvcmRcIjpudWxsLFwiZW50SWRcIjoxLFwiZW50VHlwZVwiOm51bGwsXCJuaWNrTmFtZVwiOlwiUzI2TC0wMTEwODBcIixcInBob25lXCI6bnVsbCxcImxpbmtNYW5cIjpudWxsLFwiZW1haWxcIjpudWxsLFwiYWRkcmVzc1wiOm51bGwsXCJwb3N0Y29kZVwiOm51bGwsXCJpbWFnZVVybFwiOm51bGwsXCJyZW1hcmtcIjpudWxsLFwic3RhdHVzXCI6bnVsbCxcInRpbWVab25lXCI6Mjg4MDAsXCJsYW5nXCI6XCJ6aF9DTlwiLFwicm9sZUlkXCI6bnVsbCxcImRlcHRJZFwiOm51bGwsXCJjbGllbnRUeXBlXCI6MyxcImJ1elR5cGVcIjoxLFwicm9vdEVudEVtcGxveWVlXCI6bnVsbCxcInRpbWVTY2FsZVwiOlwiMFwiLFwibWlsZWFnZVVuaXRcIjpcIjBcIixcImVudFR5cGVDb21tb25SZXFcIjp7XCJlbnRJZFwiOjEsXCJlbnRUeXBlXCI6bnVsbCxcImRlcHRJZFwiOm51bGwsXCJlbXBsb3llZUlkXCI6MTg1NDc3MDgxNjk4MjQ1MDE3Nn19IiwiaXNzIjoiYWRtaW4iLCJpYXQiOjE3MzEzMDM4MDMsImV4cCI6MTczMTkwODYwM30.Hb9rJ_1mkTaXbhdy7UddfbayEDS0FMr5YYvXjU76l4E");
        System.err.println(claims.getSubject());
    }

}