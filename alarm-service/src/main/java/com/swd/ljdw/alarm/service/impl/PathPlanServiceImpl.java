package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.constant.traslate.AddressTranslate;
import com.swd.ljdw.alarm.convertor.PathPlanConvertor;
import com.swd.ljdw.alarm.entity.dto.PathPlanSwitchDto;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanQueryDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanUpdateDto;
import com.swd.ljdw.alarm.entity.dto.res.PathPlanVo;
import com.swd.ljdw.alarm.entity.po.PathPlan;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.alarm.mapper.core.PathPlanMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.util.UserUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Service
public class PathPlanServiceImpl implements PathPlanService {
    @Autowired
    private PathPlanMapper pathPlanMapper;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarPathPlanAlarmSwitchService carPathPlanAlarmSwitchService;
    @Autowired
    private MapService mapService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public IPage<PathPlanVo> query(PathPlanQueryDto dto, TokenUser user) {
        Page<PathPlan> page = Page.of(PageUtils.toCurrentPage(dto.getOffset(), dto.getPageSize()), dto.getPageSize());
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        IPage<PathPlan> pathPlanPage = pathPlanMapper.queryByObjectTypePage(page, objectDto.getObjectId(), objectDto.getObjectType(), dto.getName());
        IPage<PathPlanVo> pathPlanVoPage = pathPlanPage.convert(PathPlanConvertor.INSTANCE::toVo);
        List<PathPlanVo> records = pathPlanVoPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return pathPlanVoPage;
        }

        // 查看该路线是否绑定告警
        List<Long> idList = records.stream().map(PathPlanVo::getId).collect(Collectors.toList());

        List<PathPlanAlarmSwitch> pathPlanAlarmSwitches = carPathPlanAlarmSwitchService.queryByPathPlanIds(idList, user.getUserId());
        Map<Long, PathPlanAlarmSwitch> pathPlanIdMap = pathPlanAlarmSwitches.stream()
                .collect(Collectors.toMap(PathPlanAlarmSwitch::getPathPlanId, alarmSwitch -> alarmSwitch, (oldVal,newVal) -> oldVal));

        // 地址解析翻译
        String lanCode = LangConstant.getTransLanCode(user.getLang());
        String noPlace = languageTransService.translate(AddressTranslate.TRANS_TYPE, AddressTranslate.CAN_NOT_GET_ADDRESS.getTransCode(), lanCode);
        records = records.stream().peek(pathPlanVo -> {
            pathPlanVo.setBound(pathPlanIdMap.containsKey(pathPlanVo.getId()));
            pathPlanVo.setPointsC(calibratePoints(pathPlanVo.getPoints(), dto.getMapType()));
            if (Objects.equals(AddressTranslate.CAN_NOT_GET_ADDRESS.getDesc(), pathPlanVo.getStartAddress())) {
                pathPlanVo.setStartAddress(noPlace);
            }
            if (Objects.equals(AddressTranslate.CAN_NOT_GET_ADDRESS.getDesc(), pathPlanVo.getEndAddress())) {
                pathPlanVo.setEndAddress(noPlace);
            }
        }).collect(Collectors.toList());
        pathPlanVoPage.setRecords(records);
        return pathPlanVoPage;
    }

    private String calibratePoints(String points, Integer mapType){
        StringJoiner stringJoiner = new StringJoiner(";");
        mapType = Objects.equals(null, mapType) ? MapConstant.MAP_BAIDU : mapType;
        String[] latLonArr;
        Coordinate coordinate;
        for (String latLon : points.split(";")) {
            latLonArr = latLon.split(",");
            coordinate = calibrateService.calCoordinate(Double.valueOf(latLonArr[0]), Double.valueOf(latLonArr[1]), mapType);
            stringJoiner.add(coordinate.getLatc()+","+coordinate.getLonc());
        }
        return stringJoiner.toString();
    }

    @Override
    public void deleteById(Long id, TokenUser user) {
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);

        PathPlan entity = pathPlanMapper.queryById(id);
        if(entity == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if(!entity.getObjectId().equals(objectDto.getObjectId()) ||
                !entity.getObjectType().equals(objectDto.getObjectType())){

            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }

        pathPlanMapper.deleteById(id);
        carPathPlanAlarmSwitchService.deleteByPathPlanId(id, user.getUserId());
    }

    @Override
    public void add(PathPlanAddDto pathPlanAddDto, TokenUser user) {
        // 经纬度校准
        calibrateService.calPathPlanAdd(pathPlanAddDto);
        pathPlanAddDto.checkParam(user.getLang());
        PathPlan pathPlan = PathPlanConvertor.INSTANCE.fromDto(pathPlanAddDto);
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        // pathPlan.setDeptId(user.getDeptId());
        pathPlan.setCreateTime(utcNowTime);
        pathPlan.setUpdateTime(utcNowTime);
        if (StringUtils.isNoneBlank(pathPlanAddDto.getXh())) {
            pathPlan.setXh(Long.valueOf(pathPlanAddDto.getXh()));
        }
        if(StringUtils.isEmpty(pathPlanAddDto.getStartAddress())){
            String address = mapService.getAddress(pathPlanAddDto.getStartLon(), pathPlanAddDto.getStartLat());
            address = address.equals("位置描述失败")?"":address;
            pathPlan.setStartAddress(address);
        }
        if(StringUtils.isEmpty(pathPlanAddDto.getEndAddress())){
            String address = mapService.getAddress(pathPlanAddDto.getEndLon(), pathPlanAddDto.getEndLat());
            address = address.equals("位置描述失败")?"":address;
            pathPlan.setEndAddress(address);
        }
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        pathPlan.setObjectId(objectDto.getObjectId());
        pathPlan.setObjectType(objectDto.getObjectType());
        pathPlanMapper.insert(pathPlan);
    }

    @Override
    public void update(PathPlanUpdateDto dto, TokenUser user) {
        dto.checkParam();
        PathPlan entity = pathPlanMapper.queryById(dto.getId());
        if(entity == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if(!entity.getObjectId().equals(objectDto.getObjectId()) ||
                !entity.getObjectType().equals(objectDto.getObjectType())){

            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        Integer mapType = dto.getMapType() == null ? MapConstant.MAP_BAIDU : dto.getMapType();
        if(dto.getPoints() != null){
            /** 经纬度校准 */
            calibrateService.calPathPlanUpdate(dto, mapType, MapConstant.MAP_ORI);
        }
        BeanUtil.copyProperties(dto, entity);
        // 更新时间和地址设置
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        entity.setUpdateTime(utcNowTime);
        if (StringUtils.isNotBlank(dto.getXh())){
            entity.setXh(Long.valueOf(dto.getXh()));
        }
        if(StringUtils.isEmpty(dto.getStartAddress())){
            String address = mapService.getAddress(dto.getStartLon(), dto.getStartLat());
            address = address.equals("位置描述失败")?"":address;
            entity.setStartAddress(address);
        }
        if(StringUtils.isEmpty(dto.getEndAddress())){
            String address = mapService.getAddress(dto.getEndLon(), dto.getEndLat());
            address = address.equals("位置描述失败")?"":address;
            entity.setEndAddress(address);
        }
        entity.setObjectId(objectDto.getObjectId());
        entity.setObjectType(objectDto.getObjectType());
        pathPlanMapper.update(entity);
    }

    @Override
    public PathPlan queryById(Long id) {
        if(id == null){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        return pathPlanMapper.queryById(id);
    }

    @Override
    public String getPathName(Long pathPlanAlarmSwitchId) {
        return pathPlanMapper.getPathName(pathPlanAlarmSwitchId);
    }

    @Override
    public List<PathPlanSwitchDto> listPathPlanByIds(List<Long> ids) {
        return pathPlanMapper.listPathPlanByIds(ids);
    }
}
