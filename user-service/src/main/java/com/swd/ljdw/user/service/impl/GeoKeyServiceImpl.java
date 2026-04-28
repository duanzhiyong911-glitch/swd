package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.BizModelConstant;
import com.swd.ljdw.user.constant.GeoKeyClientLogConstant;
import com.swd.ljdw.user.constant.GeoKeyClientTypeConstant;
import com.swd.ljdw.user.constant.PlatformConstant;
import com.swd.ljdw.user.entity.dto.EnterpriseDto;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mq.GeoKeyClientLogDto;
import com.swd.ljdw.user.entity.dto.mq.GeoKeyReqLogDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.dto.GeoKeySpecificDto;
import com.swd.ljdw.user.entity.pojo.query.GeokeyReq;
import com.swd.ljdw.user.enums.GeoKeyUseTypeEnum;
import com.swd.ljdw.user.mapper.core.GeoKeyDao;
import com.swd.ljdw.user.mapper.core.GeoKeyFunctionsMapper;
import com.swd.ljdw.user.mapper.core.GeoKeyHisDao;
import com.swd.ljdw.user.mapper.core.GeoKeyUserDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("geoKeyService")
public class GeoKeyServiceImpl implements GeoKeyService {
    @Autowired
    private GeoKeyDao geoKeyDao;
    @Autowired
    private GeoKeyHisDao geoKeyHisDao;
    @Autowired
    private GeoKeyUserService geoKeyUserService;
    @Autowired
    private CarService carService;
    @Autowired
    private GeoKeyUserDao geoKeyUserDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private GeoKeyFunctionsMapper geokeyFunctionsMapper;

    @Value("${spring.profiles.active}")
    private String environment;

    @Override
    public Boolean isExistKey(String geoKey) {
        if (StringUtil.isBlank(geoKey)) {
            return Boolean.FALSE;
        }
        return geoKeyDao.checkIsExist(geoKey);
    }

    @Override
    public Integer insert(GeoKey geoKey) {
        return geoKeyDao.insert(geoKey);
    }

    @Override
    public GeoKey getByGeoKeyId(Integer geoKeyId) {
        return geoKeyDao.getByGeoKeyId(geoKeyId);
    }

    @Override
    public List<GeoKey> getAll() {
        return geoKeyDao.getAll();
    }

    @Override
    public void update(GeoKey geoKey) {
        geoKeyDao.update(geoKey);
    }

    @Override
    public Integer updateAmount(Integer geoKeyId) {
        if (geoKeyId == null) {
            return 0;
        }
        return geoKeyDao.updateAmount(geoKeyId);
    }

    @Transactional
    @Override
    public void del(Integer geoKeyId) {
        geoKeyDao.del(geoKeyId);
        geokeyFunctionsMapper.deleteByGeoKeyId(geoKeyId);
        //删除所有用户绑定的关联关系
        geoKeyUserDao.deleteBygeoKeyId(geoKeyId);
    }

    @Override
    public Integer queryByPageCount(Integer clientType, Integer platformCode, Integer stop, Long entId) {
        Map<String, Object> params = new HashMap<>();
        params.put("clientType", clientType);
        params.put("platformCode", platformCode);
        params.put("stop", stop);
        params.put("entId", entId);
        return geoKeyDao.queryByPageCount(params);
    }

    @Override
    public List<GeoKey> queryByPage(Integer clientType, Integer platformCode, Integer stop, Integer rowCount, Integer pageNO, Long entId) {
        Map<String, Object> params = new HashMap<>();
        params.put("clientType", clientType);
        params.put("platformCode", platformCode);
        params.put("stop", stop);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));
        params.put("entId", entId);
        return geoKeyDao.queryByPage(params);
    }

    @Override
    public GeoKey getForClient(GeoKeyRequestDto geoKeyRequestDto) {
        Integer version = geoKeyRequestDto.getVersion();
        Integer clientType = geoKeyRequestDto.getClientType();
        Integer businessType = geoKeyRequestDto.getBusinessType();
        checkValidParam(clientType, businessType, version);

        Long carId = geoKeyRequestDto.getCarId();
        TokenUser tokenUser = geoKeyRequestDto.getUser();
        GeoKey parentGeoKey;
        // step1：如果客户自身配置的专用key，则优先返回专用key
        // step2：如果上级客户有配置专用key且共享给下级客户使用，则返回上级客户专用key
        //B端用户先去找上级用户是否有用户key可使用，C端用户没有上下级关系所以走公共key
        String bizModel = Objects.isNull(geoKeyRequestDto.getBizModel()) ? BizModelConstant.toB : geoKeyRequestDto.getBizModel();
        if (bizModel.equals(BizModelConstant.toB)) {
            parentGeoKey = getGeoKeyByUser(tokenUser.getEntId(), tokenUser.getEntId(), clientType);
            if (parentGeoKey != null) {
                insertReqLog(parentGeoKey, carId, geoKeyRequestDto.getLon(), geoKeyRequestDto.getLat(), businessType, tokenUser);
                return parentGeoKey;
            }
        }
        // step3：平台公共key按默认优先级返回，默认是：2.谷歌>5.pickPoint>3.百度>1.腾讯>7.高德
        Map<String, Object> params = new HashMap<>();
        params.put("platformCode", geoKeyRequestDto.getPlatformCode());
        String parsePlatforms = "";
        if (version == null) {
            parsePlatforms = "2,1";
        }
        if (version != null && version >= 3) {
            parsePlatforms = "2,5,3,1,7";
        }
        if (StringUtil.isNotBlank(parsePlatforms)) {
            List<Integer> parsePlatformList = StringUtil.getIntegerList(parsePlatforms);
            params.put("parsePlatforms", parsePlatformList);
        }
        params.put("clientType", clientType);
        parentGeoKey = getGeoKeyByPriority(params);
        // 记录查询日志
        if (null != parentGeoKey) {
            insertReqLog(parentGeoKey, carId, geoKeyRequestDto.getLon(), geoKeyRequestDto.getLat(), businessType, tokenUser);
        }
        // step4：上面三步都找不到key时，则默认返回一个不可用的key
        if (parentGeoKey == null) {
            GeoKey disableGeoKey = GeoKey.disableGeoKey(clientType);
            // 国内默认百度，海外返回默认值让前端走OSM
            if (Env.INTERNAL_DEV.getEnv().equals(environment) || Env.INTERNAL_TEST.getEnv().equals(environment)
                    || Env.INTERNAL_PRE.getEnv().equals(environment) || Env.INTERNAL_PROD.getEnv().equals(environment)) {
                disableGeoKey.setAddressParsePlatform(AddrParsePlatformConstant.MAP_BAIDU);
            } else {
                disableGeoKey.setAddressParsePlatform(AddrParsePlatformConstant.DEFAULT);
            }
            parentGeoKey = disableGeoKey;
        }
        return parentGeoKey;
    }

    /**
     * 获取特定可用Key
     */
    @Override
    public GeoKey getSpecificGeoKey(GeoKeySpecificDto geoKeySpecificDto,TokenUser tokenUser) {
        Integer version = geoKeySpecificDto.getVersion();
        Integer clientType = geoKeySpecificDto.getClientType();
        Integer businessType = geoKeySpecificDto.getBusinessType();
        checkValidParam(clientType, businessType, version);

        Integer parsePlatform = geoKeySpecificDto.getParsePlatform();

        Long carId = geoKeySpecificDto.getCarId();

        Map<String, Object> params = new HashMap<>();

        params.put("clientType", clientType);
        params.put("addressParsePlatform", parsePlatform);
        params.put("isCustom", 0);

        GeoKey geoKey = getGeoKey(params, 1);
        // 记录查询日志
        if (null != geoKey) {
            insertReqLog(geoKey, carId,
                    geoKeySpecificDto.getLon(), geoKeySpecificDto.getLat(),
                    businessType, tokenUser);
        } else {
            GeoKey reqGeoKey = new GeoKey();
            reqGeoKey.setCustom(false);
            reqGeoKey.setAddressParsePlatform(parsePlatform);
            reqGeoKey.setClientType(clientType);
            insertReqLog(reqGeoKey, carId,
                    geoKeySpecificDto.getLon(), geoKeySpecificDto.getLat(),
                    businessType, tokenUser);
        }

        return geoKey;
    }

    /**
     * @param targetentId 目标用户id
     * @return 下级本身不包含且上级的 （subordinate）若不包含下级 则返回 null（即上级不共享key 给下级用户）
     * @Author: saiuna
     * @date: 2020/11/4 14:05
     */
    private GeoKey getGeoKeyByUser(Long targetentId, Long entId, Integer clientType) {
        GeoKey geoKey = null;
        List<GeoKeyUser> keyUsers = geoKeyUserService.queryByUserId(entId);
        //查询当前用户绑定的Key
        for (GeoKeyUser keyUser : keyUsers) {
            //校验上级是否共享key
            if (!entId.equals(targetentId) && !keyUser.getSubordinate()) {
                continue;
            }
            geoKey = getGeoKey(keyUser.getGeoKeyId(), clientType);
            if (null != geoKey) {
                if(updateAmount(geoKey)) {
                    return geoKey;
                }
            }
        }
        //递归查询父级用户绑定的Key，查找最近的上游用户配置
        // 涉及用户层级改造，待产品确认逻辑
        if (entId == -1) {
            return null;
        }
        EnterpriseDto parentEnterpriseInfo = enterpriseService.getParentEnterpriseInfo(entId);
        if (parentEnterpriseInfo == null) {
            return null;
        }
        geoKey = getGeoKeyByUser(targetentId, parentEnterpriseInfo.getEntId(), clientType);
        return geoKey;
    }

    /**
     * 按照平台优先级获取Key
     */
    private GeoKey getGeoKeyByPriority(Map<String, Object> params) {
        GeoKey geoKey = null;
        String[] priorities = PlatformConstant.getKeyPriorityInfo();
        if (null != priorities && priorities.length > 0) {
            for (String prioritie : priorities) {
                params.put("addressParsePlatform", prioritie);
                geoKey = getNotCustomGeoKey(params);
                if (null != geoKey) {
                    break;
                }
            }
        }
        return geoKey;
    }

    private GeoKey getNotCustomGeoKey(Map<String, Object> params) {
        params.put("isCustom", 0);
        return getGeoKey(params, 3);
    }

    /**
     * 获取 GEO key
     *
     * @author: saiuna  获取可用的key并更新库存
     * @Date: 2020/11/3  10:29
     */
    private GeoKey getGeoKey(Map<String, Object> params, int totalCount) {
        int count = 0;
        while (true) {
            count++;
            List<GeoKey> geoKeys = null;
            try {
                geoKeys = geoKeyDao.getForClient(params);
            } catch (Exception e) {
                e.printStackTrace();
                log.error("获取GeoKey失败！", e);
                break;
            }
            //查不到可用Key直接返回
            if (null == geoKeys || geoKeys.size() == 0) {
                return null;
            }
            //可以查到Key
            GeoKey geoKey = geoKeys.get(0);
            if (updateAmount(geoKey)) {
                return geoKey;
            }

            if (count == totalCount) {
                break;
            }
        }
        return null;
    }

    private GeoKey getGeoKey(Integer geoKeyId, Integer clientType) {
        GeoKey geoKey = geoKeyDao.getByGeoKeyId(geoKeyId);
        if (geoKey == null || geoKey.getStop()) {
            return null;
        }

        // 百度key需要匹配clientType
        if (geoKey.getAddressParsePlatform() == 3 && clientType != null && !clientType.equals(geoKey.getClientType())) {
            return null;
        }

        Integer amount = Integer.valueOf(redisService.get(RedisConstant.GEG_KEY + geoKey.getGeoKeyId()));
        geoKey.setAmount(amount);
        return geoKey;
    }

    private GeoKey getGeoKeyWithFunctionId(Integer geoKeyId, Integer functionId) {
        GeoKey geoKey = geoKeyDao.getGeoKeyWithFunctionId(geoKeyId, functionId);
        if (geoKey == null || geoKey.getStop()) {
            return null;
        }

        // 百度key需要匹配clientType
        if (geoKey.getAddressParsePlatform() == 3 && !GeoKeyClientTypeConstant.CLIENT_PC.equals(geoKey.getClientType())) {
            return null;
        }

        Integer amount = Integer.valueOf(redisService.get(RedisConstant.GEG_KEY + geoKey.getGeoKeyId()));
        geoKey.setAmount(amount);
        return geoKey;
    }

    /**
     * 更新库存
     */
    private boolean updateAmount(GeoKey geoKey) {
        if (geoKey == null) {
            return false;
        }
        //用户定制Key且不进行周期重置的，不做库存管理
        if (geoKey.getPeriodType() == 0) {
            return true;
        }
        Long rows = redisService.decr(RedisConstant.GEG_KEY + geoKey.getGeoKeyId());
        // Integer rows = updateAmount(geoKey.getGeoKeyId());
        return rows >= 0;
    }

    private void insertReqLog(GeoKey geoKey, Long carId,
                                 String lon, String lat,
                                 Integer businessType, TokenUser user) {
        GeoKeyReqLogDto reqLog = new GeoKeyReqLogDto();
        BeanUtils.copyProperties(geoKey, reqLog);
        if (null != carId && !carId.equals(0L)) {
            CarDto car = carService.getByCarId(carId);
            if(car==null){
                return ;
            }
            reqLog.setCarId(car.getCarId());
            reqLog.setMachineName(car.getMachineName());
        }
        reqLog.setUserId(user.getUserId());
        reqLog.setEntId(user.getEntId());
        reqLog.setUserName(user.getUserName());
        reqLog.setRequestTime(DateTimeUtil.getNowTime());
        reqLog.setDate(DateTimeUtil.getYYMM(DateTimeUtil.getNowTime()));
        reqLog.setLon(lon);
        reqLog.setLat(lat);
        reqLog.setBusinessType(businessType);
        MqMsg<GeoKeyReqLogDto> mqMsg = new MqMsg<>();
        mqMsg.setData(reqLog);
        mqProducer.sendLogQueue(RocketMQConstant.TOPIC_GEO_KEY_REQ_LOG, JacksonUtils.getBeanToJson(mqMsg));
    }

    @Override
    public void resetGeoKeyByPeriod(Integer addressParsePlatform, Integer periodType, Integer amount) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("addressParsePlatform", addressParsePlatform);
        params.put("periodType", periodType);
        params.put("amount", amount);
        params.put("createTime", DateTimeUtil.getNowTime());
        geoKeyHisDao.insertSelected(params);
        geoKeyDao.updateAmountByPeriod(params);
    }

    @Override
    public void resetGeoKeyByPeriodMaintain(Integer periodType) {
        Map<String, Object> params = new HashMap<>();
        params.put("periodType", periodType);
        params.put("createTime", DateTimeUtil.getNowTime());
        geoKeyHisDao.insertSelected(params);
        geoKeyDao.updateAmountByPeriodInt(periodType);
        try {
            List<GeoKey> all = geoKeyDao.getAll();
            for (GeoKey geoKey:all) {
                redisService.add(RedisConstant.GEG_KEY+geoKey.getGeoKeyId(), geoKey.getAmount().toString());
            }
            log.warn("---------加载GeoKey完毕，数量="+all.size());
        } catch (Exception e) {
            log.warn("加载GeoKey失败");
            throw new RuntimeException(e);
        }
    }


    @Override
    public void insertGeoKeyClientLogs(List<GeoKeyClientLog> geoKeyClientLogs) {
        for (GeoKeyClientLog clientLog : geoKeyClientLogs) {
            if (StringUtil.isBlank(clientLog.getRouter())) {
                continue;
            }
            clientLog.setRouter(parseRouter(clientLog.getRouter()));
            clientLog.setCreateTime(DateTimeUtil.getNowTime());
            if (clientLog.getRouter().length() > 200) {
                log.warn("埋点日志的路径过长不入库，日志内容：" + clientLog);
                continue;
            }
            GeoKeyClientLogDto geoKeyClientLogDto = BeanUtil.copyProperties(clientLog, GeoKeyClientLogDto.class);
            MqMsg<GeoKeyClientLogDto> mqMsg = new MqMsg<>();
            mqMsg.setData(geoKeyClientLogDto);
            mqProducer.sendLogQueue(RocketMQConstant.TOPIC_GEO_KEY_CLIENT_LOG, JacksonUtils.getBeanToJson(mqMsg));
        }
    }

    @Override
    public Integer getListCount(Map<String, Object> map) {
        return geoKeyDao.getListCout(map);
    }

    @Override
    public JsonResult<List<GeoKey>> getList(GeokeyReq geokeyReq, TokenUser user) {
        // 如果SearchType为空，默认查询配置用户（创建用户）
        Integer searchType = geokeyReq.getSearchType();
        Integer searchPage = geokeyReq.getSearchPage();
        if (searchType == null) {
            geokeyReq.setSearchType(1);
        }
        if (searchPage == null) {
            searchPage = 0;
            geokeyReq.setSearchPage(searchPage);
        }

        Map<String, Object> map = cn.hutool.core.bean.BeanUtil.beanToMap(geokeyReq);
        Long targetEntId = 0L;
        Long queryEntId = geokeyReq.getEntId();
        queryEntId = Objects.isNull(queryEntId) ? user.getEntId() : queryEntId;
        // searchPage 查询页面，0：MapsKey，1：GeoKey管理
        if (searchPage == 1 && UserConstant.SUPER_ADMIN_NUM.equals(queryEntId)) {
            // GeoKey管理
            map.put("entId", null);
            map.put("targetEntId", null);
            targetEntId = queryEntId;
        } else if (searchPage == 1 && geokeyReq.getSearchType() == 1 && queryEntId != null) {
            // GeoKey管理 配置用户
            map.put("entId", queryEntId);
            map.put("targetEntId", null);
            targetEntId = queryEntId;
        } else if (searchPage == 1 && geokeyReq.getSearchType() == 0 && queryEntId != null) {
            // GeoKey管理 目标用户
            map.put("entId", null);
            map.put("targetEntId", queryEntId);
            targetEntId = queryEntId;
        } else if (searchPage == 0 && geokeyReq.getSearchType() == 1) {
            // MapsKey 目标用户
            map.put("entId", null);
            map.put("custom", 1);
            targetEntId = queryEntId;
            map.put("targetEntId", targetEntId);
        } else if (searchPage == 0 && geokeyReq.getSearchType() == 0) {
            // MapsKey 配置用户
            map.put("entId", user.getEntId());
            targetEntId = queryEntId;
            map.put("targetEntId", targetEntId);
        }
        String parentLink = "";
        ResDto baseEnt = enterpriseService.getBaseEnt(targetEntId);
        if (Objects.isNull(baseEnt)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        parentLink = baseEnt.getParentLink();
        map.put("parentLink", parentLink);
        Integer count = this.getListCount(map);
        List<GeoKey> geoKeys = new ArrayList<>(count);
        if (count > 0) {
            geoKeys.addAll(geoKeyDao.getList(map));

            List<Long> entIds = new ArrayList<>();
            List<Integer> geoKeyIds = new ArrayList<>();
            for (GeoKey geoKey : geoKeys) {
                entIds.add(geoKey.getEntId());
                geoKeyIds.add(geoKey.getGeoKeyId());
            }

            List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(entIds);
            Map<Long, String> entNameMap = new HashMap<>();
            enterpriseList.forEach(e -> {
                Long entId = e.getEntId();
                String entName = e.getEntName();
                entNameMap.put(entId, entName);
            });

            //处理配置项
            List<GeoKeyFunctions> geoKeyFunctionsList = geokeyFunctionsMapper.selectByGeoKeyIds(geoKeyIds);
            Map<Integer, List<Integer>> geoKeyFunctionsMap = new HashMap<>();
            geoKeyFunctionsList.forEach(GeoKeyFunctions -> {
                Integer geoKeyId = GeoKeyFunctions.getGeoKeyId();
                Integer functionId = GeoKeyFunctions.getFunctionId();
                // 将同一个geoKeyId的functionId都放到List中
                geoKeyFunctionsMap.computeIfAbsent(geoKeyId, k -> new ArrayList<>()).add(functionId);
            });

            geoKeys.forEach(e -> {
                Long entId = e.getEntId();
                e.setEntName(entNameMap.get(entId));
                //更新redis中的剩余次数
                int num = 0;
                String s = redisService.get(RedisConstant.GEG_KEY + e.getGeoKeyId());
                if (CharSequenceUtil.isNotBlank(s)) {
                    num = Integer.parseInt(s);
                }
                if (num < 0) {
                    num = 0;
                }
                e.setAmount(num);
                e.setFunctions(geoKeyFunctionsMap.get(e.getGeoKeyId()));
            });
        }
        return JsonResponseUtil.succ(geoKeys, count, geokeyReq.getPageIndex(),geokeyReq.getPageSize());
    }

    @Override
    public List<GeoKey> getExportList(GeokeyReq geokeyReq, TokenUser user) {
        // 如果SearchType为空，默认查询配置用户（创建用户）
        return this.getList(geokeyReq, user).getData();
//        Integer searchType = geokeyReq.getSearchType();
//        Integer searchPage = geokeyReq.getSearchPage();
//        if (searchType == null) {
//            geokeyReq.setSearchType(1);
//        }
//        if (searchPage == null) {
//            searchPage = 0;
//            geokeyReq.setSearchPage(searchPage);
//        }
//        Map<String, Object> map = cn.hutool.core.bean.BeanUtil.beanToMap(geokeyReq);
//        //是否管理员，如果是管理员
//        boolean isAdmin = RoleUtils.isSwdSuperAdmin(user.getRoleId());
//        Long queryEntId = geokeyReq.getEntId();
//        Long targetEntId = 0L;
//        // 查询页面，0：GOOGLE API，1：GeoKey管理(管理员)
//        queryEntId = Objects.isNull(queryEntId)?user.getEntId():queryEntId;
//        if (searchPage == 1 && !isAdmin) {
//            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//        } else if (searchPage == 1 && UserConstant.SUPER_ADMIN_NUM.equals(queryEntId)) {
//            // GeoKey管理
//            map.put("entId", null);
//            map.put("targetEntId", null);
//            targetEntId = queryEntId;
//        } else if (searchPage == 1 && geokeyReq.getSearchType() == 1 && queryEntId != null) {
//            // GeoKey管理 配置用户
//            map.put("entId", queryEntId);
//            map.put("targetEntId", null);
//            targetEntId = queryEntId;
//        } else if (searchPage == 1 && geokeyReq.getSearchType() == 0 && queryEntId != null) {
//            // GeoKey管理 目标用户
//            map.put("entId", null);
//            map.put("targetEntId", queryEntId);
//            targetEntId = queryEntId;
//        } else if (searchPage == 0 && geokeyReq.getSearchType() == 1) {
//            // GOOGLE API 配置用户
//            map.put("entId", queryEntId);
//            targetEntId = queryEntId;
//            map.put("targetEntId", targetEntId);
//        } else if (searchPage == 0 && geokeyReq.getSearchType() == 0) {
//            // GOOGLE API 目标用户
//            map.put("entId", user.getEntId());
//            targetEntId = queryEntId;
//            map.put("targetEntId", targetEntId);
//        }
//        String parentLink = "";
//        ResDto baseEnt = enterpriseService.getBaseEnt(targetEntId);
//        if (Objects.isNull(baseEnt)){
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        parentLink = baseEnt.getParentLink();
//        map.put("parentLink", parentLink);
//        Integer count = this.getListCount(map);
//        List<GeoKey> geoKeys = new ArrayList<>(count);
//        if (count > 0) {
//            geoKeys.addAll(geoKeyDao.getList(map));
//            List<Long> entIds = geoKeys.stream().map(e -> e.getEntId()).collect(Collectors.toList());
//            List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(entIds);
//            Map<Long, String> entIdNameMap = new HashMap<>();
//            enterpriseList.forEach(e -> {
//                Long entId = e.getEntId();
//                String entName = e.getEntName();
//                entIdNameMap.put(entId, entName);
//            });
//            geoKeys.forEach(e -> {
//                Long entId = e.getEntId();
//                e.setEntName(entIdNameMap.get(entId));
//                //更新redis中的剩余次数
//                int num = 0;
//                String s = redisService.get(RedisConstant.GEG_KEY + e.getGeoKeyId());
//                if (CharSequenceUtil.isNotBlank(s)) {
//                    num = Integer.parseInt(s);
//                }
//                if (num < 0) {
//                    num = 0;
//                }
//                e.setAmount(num);
//            });
//        }
//        return geoKeys;
    }

    private String parseRouter(String sourceRouters) {
        String[] routers = sourceRouters.split(">");
        StringBuilder cnRouters = new StringBuilder();
        for (int i = 0; i < routers.length; i++) {
            String cnRouter = GeoKeyClientLogConstant.getRouterName(routers[i]);
            cnRouter = (cnRouter == null || "".equals(cnRouter)) ? routers[i] : cnRouter;
            if (i == routers.length - 1) {
                cnRouters = cnRouters.append(cnRouter);
            } else {
                cnRouters = cnRouters.append(cnRouter).append(">");
            }

        }
        return cnRouters.toString();
    }

    /**
     * 校验参数是否合法
     */
    private void checkValidParam(Integer clientType, Integer businessType, Integer version) {
        if (clientType == null) {
            return;
        }
        // 校验
        if (Objects.equals(0, clientType)
                || (version != null && version > 3)) {
            boolean contain = GeoKeyUseTypeEnum.contain(businessType);
            if (!contain) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetGeoKeyDecr() {
        List<GeoKey> list= geoKeyDao.getAll();
        for (GeoKey geoKey:list) {
            String redisAmount=redisService.get(RedisConstant.GEG_KEY+geoKey.getGeoKeyId());
            if(redisAmount!=null){
                Integer amount= Integer.valueOf(redisAmount);
                geoKey.setAmount(amount<=0?0:amount);
                geoKeyDao.updateAmountByGeoKeyId(geoKey);
            }
        }
    }

    @Override
    public GeoKey getCustomGeoKey(Long entId, Integer platformCode, Integer addressParsePlatform) {
        Map<String, Object> params = new HashMap<>();
        params.put("entId", entId);
        params.put("platformCode", platformCode);
        params.put("addressParsePlatform", addressParsePlatform);
        GeoKey customGeoKey = geoKeyDao.getCustomGeoKey(params);
        updateAmount(customGeoKey);
        return customGeoKey;
    }

    @Override
    public GeoKey authCheck(TokenUser tokenUser, Integer functionId, Integer exportAmount) {
        Long entId = tokenUser.getEntId();
        String parentLink = enterpriseService.getIndexParentLinkStr(entId);
        String[] parentEntIds = parentLink.split("\\.");
        List<Long> parentEntIdList = Arrays.stream(parentEntIds)
                .map(Long::parseLong)
                .collect(Collectors.toList());

        //查询当前用户绑定的Key
        List<GeoKeyUser> keyUsers = geoKeyUserService.queryByUserIds(parentEntIdList);

        GeoKey geoKey = null;
        Integer totalAmount = 0;
        for (GeoKeyUser keyUser : keyUsers) {
            //当前用户或者校验上级是否共享key
            Long fkId = keyUser.getFkId();
            if (entId.equals(fkId) || keyUser.getSubordinate()) {
                geoKey = getGeoKeyWithFunctionId(keyUser.getGeoKeyId(), functionId);
                if (Objects.nonNull(geoKey)) {
                    totalAmount += geoKey.getAmount();
                    if (totalAmount <= exportAmount) {
                        continue;
                    }
                    geoKey.setAmount(totalAmount);
                    return geoKey;
                } else if (totalAmount > 0) {
                    geoKey = new GeoKey();
                    geoKey.setAmount(totalAmount);
                }
            }
        }
        return geoKey;
    }

}
