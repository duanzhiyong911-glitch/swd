package com.swd.ljdw.location.consumer.service.transfer;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.location.config.ConsumerConfig;
import com.swd.ljdw.location.consumer.service.GwPositionService;
import com.swd.ljdw.location.consumer.service.TerminalCacheService;
import com.swd.ljdw.location.consumer.service.locparse.BaiduApiService;
import com.swd.ljdw.location.consumer.service.locparse.CellIdService;
import com.swd.ljdw.location.consumer.service.locparse.WayzApiService;
import com.swd.ljdw.location.entity.dto.comsumer.CellId;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.address.AddressParseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Component
@Slf4j
public class CellPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private CellIdService cellIdService;
    @Autowired
    private BaiduApiService baiduApiService;
    @Autowired
    private ConsumerConfig consumerConfig;

    @Autowired
    private RedisService redisService;
    @Autowired
    private WayzApiService wayzApiService;
    @Autowired
    private AddressParseHandler addressParseHandler;
    @Autowired
    @Lazy
    private GwPositionService positionService;

    @Value("${spring.profiles.active}")
    private String environment;

    @Override
    public int supportPointType() {
        return PositionEumDef.POINT_TYPE_CELL;
    }

    @Override
    public GwPosition transfer(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
//        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Integer machineTypeId = carInfoVo.getMachineTypeId();

//        if (machineTypeId.equals(MachineTypeID.R12LC)){
//            // 登录标识
//            String loginSign = redisService.get(RedisConstant.LOGIN_SIGN_KEY, ter.getImei());
//            if (CharSequenceUtil.isEmpty(loginSign) || !loginSign.equals(RedisConstant.LOGIN_SIGN)){
//                log.warn("非登录初次定位，imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
//                return null;
//            }
//        }
        //状态包直接复用上一次有效定位，无需再次解析基站定位
        if (position.getTerStatusFlag()) {
            log.info("imei={},状态包直接复用上一次有效定位，无需再次解析基站定位，原始数据={}", position.getImei(), position);
            return position;
        }
//        if (!MachineTypeID.lbsLocationMachineIds.contains(machineTypeId)) {
//            log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
//            return null;
//        }
//        if (consumerConfig.getLbsLocationOnlyFirstAllowMachineIds().contains(machineTypeId) && Objects.nonNull(prePosition)) {
//            log.warn("非初次定位，imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
//            return null;
//        }
        if (MachineTypeID.CELL_POINT_TYPE_REUSE_LAST_POS.contains(machineTypeId) && Objects.nonNull(prePosition)) {
            reuseLastPos(prePosition, position);
            return position;
        }
//        if (position.getLbsInfo() == null) {
//            log.warn("imei={},定位类型为基站定位{}，基站数据不存在，原始数据={}", position.getImei(), position.getPointType(), position);
//            return null;
//        }

        LBSInfo lbsInfo = position.getLbsInfo();

//        if (lbsInfo.getMnc() == null || lbsInfo.getMcc() == null || lbsInfo.getLac() == null || lbsInfo.getCellId() == null) {
//            log.warn("imei={},定位类型为基站定位，基站数据不完整，原始数据={}", position.getImei(), position);
//            return null;
//        }

        //碧桂园总部的设备，基站定位特殊处理
//        List<String> excludeCellIds = terminalCacheService.getExcludeCellIds(position.getImei());
//        if (excludeCellIds != null && excludeCellIds.size() > 0 && excludeCellIds.contains(lbsInfo.getCellId().toString())) {
//            log.warn("imei={},基站定位，基站ID命中排除名单={},原始数据={}", position.getImei(), JSONObject.toJSONString(excludeCellIds), position);
//            return null;
//        }

        Map<String, Integer> params = new HashMap<>();
        params.put("mcc", lbsInfo.getMcc());
        params.put("mnc", lbsInfo.getMnc());
        params.put("lac", lbsInfo.getLac());
        params.put("cellId", lbsInfo.getCellId());
        CellId cellId = cellIdService.queryByParam(params);
        if(Objects.nonNull(cellId) && cellId.getFlag() == 1) {
            position.setLon(Double.valueOf(cellId.getLon()));
            position.setLat(Double.valueOf(cellId.getLat()));
            log.info("imei={},定位类型为基站定位，成功解析经纬度数据：lng={},lat={}", position.getImei(), position.getLon(), position.getLat());
            return position;
        }
        // 去调用第三方接口
        Point point = queryBaseLocation(position);
        if (Objects.isNull(point)) {
//            log.error("imei={},调用lbs定位接口失败，原始数据={}", position.getImei(), position);
            return null;
        }
        position.setLon(point.getX());
        position.setLat(point.getY());

        CellId cellIdDb = cellId;
        if (Objects.isNull(cellId)) {
            cellIdDb = new CellId();
        }
        cellIdDb.setMcc(lbsInfo.getMcc());
        cellIdDb.setMnc(lbsInfo.getMnc());
        cellIdDb.setLac(lbsInfo.getLac());
        cellIdDb.setCellId(lbsInfo.getCellId());
        cellIdDb.setLon(Objects.toString(point.getX()));
        cellIdDb.setLat(Objects.toString(point.getY()));
        cellIdDb.setFlag(1);
        cellIdDb.setLngLat(0L);
        cellIdDb.setCreateTime(new Date());
        if (Objects.isNull(cellId)) {
            cellIdService.insert(cellIdDb);
        } else {
            cellIdService.update(cellIdDb);
        }
        return position;
    }

    // wifi定位
    // [{"mac":"EC:B9:70:AB:EF:67","orgMac":"7Llwq+9n","signal":57},{"mac":"EE:B9:70:5B:EF:67","orgMac":"7rlwW+9n","signal":57},{"mac":"A0:DF:15:F2:8C:54","orgMac":"oN8V8oxU","signal":63},{"mac":"30:4A:26:DF:A4:47","orgMac":"MEom36RH","signal":83},{"mac":"B8:9F:09:46:89:22","orgMac":"uJ8JRoki","signal":29}]}
    //     {"location":{"lat":23.43499473,"lng":113.1844698,"accuracy":15}}
    public static void main(String[] args) {
        String url = CharSequenceUtil.format("https://positioning.hereapi.com/v2/locate?apiKey={}", "5imoo4oma5jcreaiI9jwQDPtjaspGJODpcH98tT3eNE");
        JSONObject params = new JSONObject();

//        JSONObject client = new JSONObject();
//        client.put("manufacturer", "Lemon");
//        client.put("model", "Flagship X1");
//        client.put("name", "FinderApp");
//        client.put("version", "2.0.31");
//
//        params.put("client", client);
        // 解析LBS定位
        JSONArray ltes = new JSONArray();
        JSONObject lte1 = new JSONObject();
        lte1.put("mcc", 502);
        lte1.put("mnc", 19);
        lte1.put("cid", 12135093);
        ltes.add(lte1);
        params.put("lte", ltes);

        // 解析wifi定位
//        JSONArray wlans = new JSONArray();
//        JSONObject wlan1 = new JSONObject();
//        wlan1.put("mac", "EC:B9:70:AB:EF:67");
//        wlan1.put("rss", -57);
//        wlans.add(wlan1);
//        JSONObject wlan2 = new JSONObject();
//        wlan2.put("mac", "EE:B9:70:5B:EF:67");
//        wlan2.put("rss", -57);
//        wlans.add(wlan2);
//        JSONObject wlan3 = new JSONObject();
//        wlan3.put("mac", "A0:DF:15:F2:8C:54");
//        wlan3.put("rss", -63);
//        wlans.add(wlan3);
//        JSONObject wlan4 = new JSONObject();
//        wlan4.put("mac", "30:4A:26:DF:A4:47");
//        wlan4.put("rss", -83);
//        wlans.add(wlan4);
//        JSONObject wlan5 = new JSONObject();
//        wlan5.put("mac", "B8:9F:09:46:89:22");
//        wlan5.put("rss", -85);
//        wlans.add(wlan5);
//        params.put("wlan", wlans);

        String s = JSONObject.toJSONString(params);
        System.out.println("请求参数：" + s);
        HttpResponse execute = HttpUtil.createPost(url)
                .body(s)
                // 设置请求超时时间，单位为毫秒
                .timeout(10000)
                // 设置连接超时时间，单位为毫秒
                .setConnectionTimeout(10000)
                .contentType("application/json").execute();
        System.out.println(execute);
    }

    private void reuseLastPos(GwPosition prePosition, GwPosition position) {
        position.setLat(prePosition.getLat());
        position.setLon(prePosition.getLon());
        position.setPointType(prePosition.getPointType());
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }


    // LBS定位
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:10201979(9BAB7B)
    //     {"location":{"lat":3.09936762,"lng":101.59744263,"accuracy":754}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:6868848(68CF70)
    //     {"location":{"lat":3.12936544,"lng":101.62248373,"accuracy":469}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:5770597(580D65)
    //     {"location":{"lat":3.10062289,"lng":101.57718658,"accuracy":565}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:5324871(514047)
    //     {"location":{"lat":3.09562325,"lng":101.56229496,"accuracy":382}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:16569015(FCD2B7)
    //     {"location":{"lat":3.07936907,"lng":101.42745495,"accuracy":651}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:6917676(698E2C)
    //     {"location":{"lat":3.07812452,"lng":101.43462181,"accuracy":315}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:6917674(698E2A)
    //     {"location":{"lat":3.07624698,"lng":101.43642426,"accuracy":996}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:6917669(698E25)
    //     {"location":{"lat":3.07249188,"lng":101.43745422,"accuracy":395}}
    // MCC:502(01F6),MNC:19(13),LAC:0(0000),Cell ID:12135093(B92AB5)
    //     {"location":{"lat":3.08499098,"lng":101.61838531,"accuracy":350}}

    /**
     * @Date 2021/12/14 14:32
     * @Author XQC
     * @Description 查询LBS  根据基站查询经纬度
     */
    private Point queryBaseLocation(GwPosition position) {
        String imei = position.getImei();
        LBSInfo lbsInfo = position.getLbsInfo();
        if (Objects.isNull(lbsInfo)) {
            return null;
        }
        if (Objects.isNull(lbsInfo.getMcc()) || lbsInfo.getMcc().equals(0)) {
            log.info("imei={},无效基站信息！基站信息解析失败，原始数据：{}", imei, JSONObject.toJSONString(position));
            return null;
        }
        // 海外LBS定位使用维智进行解析，涉及到成本费用，目前只开放给配置的imei进行使用
        if (environment.startsWith(Env.ABROAD_PROD.getEnv()) && positionService.isLbsAndWifiAbroadImeiSet(position.getImei())) {
            return addressParseHandler.lbsList2PointAbroad(imei, Collections.singletonList(lbsInfo));
        } else {
            return addressParseHandler.lbsList2Point(imei, Collections.singletonList(lbsInfo));
        }
//        return baiduApiService.lbsList2Point(position.getImei(), Collections.singletonList(lbsInfo));
    }

}
