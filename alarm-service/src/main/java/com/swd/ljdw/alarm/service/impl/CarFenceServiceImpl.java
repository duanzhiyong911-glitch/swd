package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.constant.traslate.GeoConstant;
import com.swd.ljdw.alarm.convertor.CarFenceConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceEditVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.Area;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.CarFenceAlarmMapper;
import com.swd.ljdw.alarm.mapper.core.CarFenceMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarFenceConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Service
public class CarFenceServiceImpl implements CarFenceService {
    @Autowired
    private CarFenceMapper carFenceMapper;
    @Autowired
    private CarFenceAlarmMapper carFenceAlarmMapper;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarFenceBoundService carFenceBoundService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private UserService userService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MQProducer mQProducer;


    @Override
    public List<CarFence> getByUserIdAndUserType(Long userId, Integer userType) {
        Map<String,Object> params=new HashMap<>();
        params.put("userId", userId);
        params.put("userType", userType);
        return carFenceMapper.getByUserIdAndUserType(params);
    }

    @Override
    public List<CarFence> getSimpleInfoByUserIdAndUserType(Long userId, Integer userType) {
        Map<String,Object> params=new HashMap<>();
        params.put("objectId", userId);
        params.put("objectType", userType);
        return carFenceMapper.getByUserIdAndUserType(params);
    }

    /**
     * 获取围栏列表.
     *
     * @param fenceVo 电子围栏VO
     * @return the page vo
     */
    @Override
    public IPage<CarFenceVo> getCarFenceList(CarFenceDto fenceVo){
        Long carId = fenceVo.getCarId();
        fenceVo.setFenceType(0);
        if (fenceVo.getMapType() == null) {
            fenceVo.setMapType(MapConstant.MAP_BAIDU);
        }
        //正常分页
        IPage<CarFence> carFencePage = Objects.isNull(carId)?queryByDeptIdPage(fenceVo): getFencesPageByCarId(fenceVo);
        List<CarFence> carFences = carFencePage.getRecords();
        //查询绑定车辆数量
        List<Long> carFenceIds= carFences.stream().map(CarFence::getCarFenceId).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(carFenceIds)){
            List<CarFenceSta> carFenceStaes= carFenceBoundService.groupByCarFenceId(carFenceIds);
            if(CollectionUtils.isNotEmpty(carFenceStaes)){
                Map<Long,Integer> carFenceMap=new HashMap<>();
                carFenceStaes.stream().forEach(cfs -> carFenceMap.put(cfs.getCarFenceId(), cfs.getCarNum()));
                carFences.stream().forEach(cf -> {
                    Integer carNum=carFenceMap.get(cf.getCarFenceId());
                    if(carNum!=null){
                        cf.setCarNum(carNum);
                    }
                });
            }
        }
        //经纬度校准
        carFences.stream().forEach(carFence -> {
            carFence.setSourcePoints(carFence.getPoints());
            calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, fenceVo.getMapType());
        });
        return carFencePage.convert(CarFenceConvertor.INSTANCE::toVo);
    }

    @Override
    public Integer getCarFenceListCountFeign(CarFenceDto fenceVo) {
        fenceVo.setFenceType(0);
        if (fenceVo.getMapType() == null) {
            fenceVo.setMapType(MapConstant.MAP_BAIDU);
        }
        return queryByUserIdPageCount(fenceVo);
    }


    /**
     * 根据carId 查
     *
     * @param fenceVo the fence vo
     * @return the fences page by car id
     */
    private IPage<CarFence> getFencesPageByCarId(CarFenceDto fenceVo) {
        return queryByUserIdPageBoundFirst(fenceVo);
    }

    @Override
    public IPage<CarFence> queryByUserIdPageBoundFirst(CarFenceDto fenceVo) {
        Map<String, Object> params = BeanUtil.beanToMap(fenceVo, false, true);
        return carFenceMapper.queryByUserIdPageBoundFirst(Page.of(fenceVo.getPageIndex(), fenceVo.getPageSize()), params);
    }

    @Override
    public IPage<CarFence> queryByDeptIdPage(CarFenceDto fenceVo) {
        Map<String, Object> params = BeanUtil.beanToMap(fenceVo, false, true);
        Page<CarFence> page = Page.of(PageUtils.toCurrentPage(fenceVo.getOffset(), fenceVo.getPageSize()), fenceVo.getPageSize());
        return carFenceMapper.queryByDeptIdPage(page, params);
    }

    @Override
    public Integer queryByUserIdPageCount(CarFenceDto fenceVo) {
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(fenceVo), HashMap.class);
        return carFenceMapper.queryByUserIdPageCount(params);
    }

    @Override
    public List<CarFence> getByIds(List<Long> carFenceIds) {
        return carFenceMapper.getByIds(carFenceIds);
    }

    @Override
    public CarFence getByIdAndMapType(Long carFenceId, Integer mapType) {
        CarFence carFence = carFenceMapper.getById(carFenceId);
        if(carFence == null){
            return carFence;
        }
        if(GeoConstant.FENCE_ROUND.getType().equals(carFence.getType()) || GeoConstant.FENCE_POLYGON.getType().equals(carFence.getType())){
            //modify by hugc 将wsg84的坐标点也返回
            carFence.setSourcePoints(carFence.getPoints());
            calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, mapType);
        }
        return carFence;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insert(TokenUser user, CarFence carFence, Integer mapType, String lang){
        Assert.hasLength(carFence.getName(), DetailedErrorType.PARAM_IS_NULL);
        if (carFence.getName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        Assert.notNull(carFence.getObjectId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carFence.getType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carFence.getPoints(), DetailedErrorType.PARAM_IS_NULL);
        // 行政围栏
        if (GeoConstant.FENCE_ADMINISTRATIVE.getType().equals(carFence.getType())) {
            Assert.notNull(carFence.getAdcode(), DetailedErrorType.PARAM_IS_NULL);
            Area code = areaService.getByCode(carFence.getAdcode());
            if (code == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            //modify by hugc 20220825 去掉省级判定 code.getLevel() == 1
            else if (code.getLevel() == 0) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            //自行补全区域完整名称
            if (StringUtils.isBlank(carFence.getAreaName()) && code.getLevel() != 0) {
                List<Area> paths = areaService.queryRecursiveByCode(code.getAdcode());
                Collections.reverse(paths);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < paths.size(); i++) {
                    Area item = paths.get(i);
                    if (StringUtils.isBlank(item.getParent())) {
                        continue;
                    }
                    sb.append(item.getName());
                    if (i != paths.size() - 1) {
                        sb.append("-");
                    }
                }
                carFence.setAreaName(sb.toString());
            }
        }
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        if(carFence.getInSwitch()==null){
            carFence.setInSwitch(true);
        }
        if(carFence.getOutSwitch()==null){
            carFence.setOutSwitch(true);
        }
        if (GeoConstant.FENCE_ROUND.getType().equals(carFence.getType())) {
            Assert.notNull(carFence.getRadius(), DetailedErrorType.PARAM_IS_NULL);
        } else {
            carFence.setRadius(0);
        }
        if(carFence.getFenceType()==null){
            carFence.setFenceType(0);
        }
        if(carFence.getPushSubFlag()==null){
            carFence.setPushSubFlag(false);
        }
        if (carFence.getPublicFlag() == null) {
            carFence.setPublicFlag(0);
        }
        if (carFence.getPlatform() == null) {
            carFence.setPlatform(0);
        }
        if (carFence.getIsSupportControlPoil() == null) {
            carFence.setIsSupportControlPoil(0);
        }
        checkControlPoilPermission(user, carFence);
        /** 经纬度校准 */
        calibrateService.calCarFence(carFence, mapType, MapConstant.MAP_ORI);
        return insertAndSyn(carFence);
    }

    @Override
    @Transactional
    public Long insertAndSyn(CarFence carFence) {
        carFence.setCreateTime(DateTimeUtil.getUTCNowTime());
        Long carFenceId=insert(carFence);
        carFence.setCarFenceId(carFenceId);
        // 公有围栏只存redis不发送mq
        if (carFence.getPublicFlag().equals(CarFenceConstant.PUBLIC_FENCE)) {
            redisUtils.sSet(RedisConstant.CAR_FINANCE_PUBLIC_FENCE_SET, String.valueOf(carFenceId));
            return carFenceId;
        }

        /**同步到redis*/
        redisUtils.set(RedisConstant.REDIS_TER_CARFENCE+carFenceId, JacksonUtils.getBeanToJson(carFence));
        //modify by xuejun on 2019-09-17 适用于所有下级用户的围栏
        if(carFence.getFenceType() ==1) {
            redisUtils.hset(RedisConstant.REDIS_TER_CARFENCE+RedisConstant.REDIS_FENCE_TEAM+
                    carFence.getObjectId()+"#"+carFence.getObjectType() +"#"+carFence.getFenceType(), carFence.getCarFenceId()+"", JacksonUtils.getBeanToJson(carFence));
        }
        return carFenceId;
    }

    private Long insert(CarFence carFence) {
        carFenceMapper.insert(carFence);
        return carFence.getCarFenceId();
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(TokenUser user, CarFence carFence, Integer mapType, String lang){
        CarFence carFenceDB = getById(carFence.getCarFenceId());
        if(carFenceDB==null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (carFence.getType() != null) {
            carFenceDB.setType(carFence.getType());
            //圆形
            if (carFence.getType() == 0) {
                Assert.notNull(carFence.getRadius(), DetailedErrorType.PARAM_IS_NULL);
            }
        }
        if(carFence.getRadius()!=null){
            carFenceDB.setRadius(carFence.getRadius());
        }
        if(carFence.getName()!=null){
            carFenceDB.setName(carFence.getName());
        } else if (carFence.getName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if(carFence.getInSwitch()!=null){
            carFenceDB.setInSwitch(carFence.getInSwitch());
        }
        if(carFence.getOutSwitch()!=null){
            carFenceDB.setOutSwitch(carFence.getOutSwitch());
        }
        if(carFence.getPoints()!=null){
            // 经纬度校准
            calibrateService.calCarFence(carFence, mapType, MapConstant.MAP_ORI);
            carFenceDB.setPoints(carFence.getPoints());
        }
        if(carFence.getFenceType()!=null){
            carFenceDB.setFenceType(carFence.getFenceType());
        }
        if(carFence.getPushSubFlag()!=null){
            carFenceDB.setPushSubFlag(carFence.getPushSubFlag());
        }
        if (carFence.getIsSupportControlPoil() != null) {
            checkControlPoilPermission(user, carFence);
            carFenceDB.setIsSupportControlPoil(carFence.getIsSupportControlPoil());
        }
        //增加围栏限速字段设置
        if(Objects.nonNull(carFence.getSpeedLimitSwitch())){
            carFenceDB.setSpeedLimitSwitch(carFence.getSpeedLimitSwitch());
        }
        if(Objects.nonNull(carFence.getSpeedLimit())){
            carFenceDB.setSpeedLimit(carFence.getSpeedLimit());
        }
        updateAndSyn(carFenceDB);
    }

    @Override
    public CarFence getById(Long carFenceId) {
        return carFenceMapper.getById(carFenceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAndSyn(CarFence carFence) {
        update(carFence);
        /* 同步到redis*/
        redisUtils.set(RedisConstant.REDIS_TER_CARFENCE+carFence.getCarFenceId(), JacksonUtils.getBeanToJson(carFence));
        //modify by xuejun on 2019-09-17 适用于所有下级用户的围栏
        if(carFence.getFenceType() ==1) {
            redisUtils.hset(RedisConstant.REDIS_TER_CARFENCE+RedisConstant.REDIS_FENCE_TEAM+
                    carFence.getObjectId()+"#"+carFence.getObjectType() + "#"+carFence.getFenceType(), carFence.getCarFenceId()+"", JacksonUtils.getBeanToJson(carFence));
        }
    }

    private void update(CarFence carFence) {
        carFenceMapper.update(carFence);
    }

    /**
     * 校验用户创建/修改围栏是否有对应断油电权限
     * @param user
     * @param carFence
     */
    private void checkControlPoilPermission(TokenUser user, CarFence carFence) {
        Integer type = carFence.getIsSupportControlPoil();
        if (!Objects.equals(type, 0)) {
            RemoteEntAuthConfigResDto entAuthConfig = userService.getEntAuthConfigByEntId(user.getEntId());
            List<Integer> configItemList = Optional.ofNullable(entAuthConfig)
                    .map(RemoteEntAuthConfigResDto::getConfigItem)
                    .orElse(null);
            if (CollectionUtils.isEmpty(configItemList) || !configItemList.contains(type)) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
        }
    }

    @Override
    //	@Transactional   去掉事务管理 --更新redis围栏绑定出现查数据库读到脏数据
    public void delAndSyn(Long carFenceId) {
        CarFence carFence = carFenceMapper.getById(carFenceId);
        if(carFence==null) {
            return;
        }
        del(carFenceId);
        carFenceAlarmMapper.deleteByUserIdAndFenceId(carFenceId, DateTimeUtil.getUTCNowTime());
        //删除redis中围栏数据
        redisUtils.del(RedisConstant.REDIS_TER_CARFENCE+carFenceId);
        //modify by xuejun on 2019-09-17 适用于所有下级用户的围栏
        if(carFence.getFenceType() == 1) {
            redisUtils.del(RedisConstant.REDIS_TER_CARFENCE+RedisConstant.REDIS_FENCE_TEAM+
                    carFence.getObjectId()+"#"+carFence.getObjectType() + "#"+carFence.getFenceType(),carFenceId+"");
        }
        //查询车辆信息
        List<CarFenceBound> carFenceBounds = carFenceBoundService.getByCarFenceId(carFenceId);
        if(CollectionUtils.isEmpty(carFenceBounds)){
            return;
        }
        List<Long> carIds=new ArrayList<>();
        for(CarFenceBound carFenceBound:carFenceBounds){
            carIds.add(carFenceBound.getCarId());
        }
        List<CarVo> cars = deviceService.getByCarIds(carIds);
        for(CarVo car:cars){
            // todo 可以批量
            List<CarFenceBound> carFenceBoundSingles = carFenceBoundService.getByCarId(car.getCarId());
            List<Long> carFenceIds = carFenceBoundSingles.stream().map(CarFenceBound::getCarFenceId).collect(Collectors.toList());
            //同步到redis中车辆的标注
            redisUtils.hset(RedisConstant.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_CAR_FENCE, JacksonUtils.getBeanToJson(carFenceIds));
        }
    }

    @Override
    public void del(Long carFenceId) {
        carFenceMapper.del(carFenceId);
    }

    @Override
    public void batchTransfer(CarFence carFence) {
        //默认不支持围栏断油电
        carFence.setIsSupportControlPoil(0);
        insertAndSyn(carFence);
    }

    @Override
    public void batchTransfer(Long targetObjectId, Integer objectType, String carfenceIds) {
        String[] carfenceIdsSplit = carfenceIds.split(",");
        List<Long> carfenceIdList = Arrays.asList(carfenceIdsSplit)
                .stream()
                .map(id->Long.valueOf(id)).collect(Collectors.toList());

        List<CarFence> carFenceList = this.getByIds(carfenceIdList);
        for (CarFence carFence : carFenceList){
            carFence.setObjectId(targetObjectId);
            carFence.setFenceType(objectType);
            this.batchTransfer(carFence);
        }
    }

    @Override
    public CarFenceEditVo add(CarFenceEditDto carFenceEditDto, TokenUser userToken) {
        CarFence carFence = CarFenceConvertor.INSTANCE.fromDto(carFenceEditDto);
        ObjectDto objectDto = UserUtils.getObjectDto(userToken);
        carFence.setObjectId(objectDto.getObjectId());
        carFence.setObjectType(objectDto.getObjectType());
        Long insert = this.insert(userToken, carFence, carFenceEditDto.getMapType(), userToken.getLang());
        CarFenceEditVo carFenceResult = new CarFenceEditVo();
        carFenceResult.setCarFenceId(insert);
        carFenceResult.setCarNum(null);
        return carFenceResult;
    }

    @Override
    public List<CarFence> getByObjectIdAndObjectType(Long objectId, Integer objectType) {
        return carFenceMapper.getByObjectIdAndObjectType(objectId, objectType);
    }

    @Override
    public List<CarFenceBound> getFenceBoundCarsByFenceIds (List<Long> fenceIds) {

        return carFenceBoundService.getFenceBoundCarsByFenceIds(fenceIds);
    }

}
