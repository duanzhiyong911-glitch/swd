package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.res.CarGroupFind;
import com.swd.ljdw.device.entity.pojo.CarFrontierData;
import com.swd.ljdw.device.entity.pojo.Point;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import com.swd.ljdw.device.entity.pojo.vo.CarRegionFindVO;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.GeoUtil;
import com.swd.ljdw.device.util.PositionBusinessUtil;
import com.swd.ljdw.device.util.PositionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class CarRegionFindServiceImpl implements CarRegionFindService {

    @Autowired
    private CarService carService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarFuntionService carFuntionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private VersionService versionService;
    @Autowired
    private EnterpriseService enterpriseService;

    public CarGroupFind carFind(CarRegionFindVO req, TokenUser user){
        req.setUserId(user.getUserId());
        req.setUserType(user.getUserType());
        Long userId = user.getUserId();
        Integer mapType = Objects.isNull(req.getMapType())?MapConstant.MAP_BAIDU:req.getMapType();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if (Objects.nonNull(req.getEntId())){
            objectDto.setObjectId(req.getEntId());
        }
        //车辆用户
        if (UserUtils.singleDevice(user)) {
            return getCarGroupsByAccountCar(userId, mapType,req, user.getEntId());
        }
        /**查询车辆信息和最后状态*/
        //从redis获取最后位置信息，数据库数据更新比redis慢
        List<TreeCarFind> cars = getCarAndStatusByGroupId(mapType, req, objectDto.getObjectId(), objectDto.getObjectType());
        CarGroupFind returnCarGroup= groupCarsFilter(cars, req);
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(returnCarGroup.getAllCars());
        pointTypeCustom(returnCarGroup.getOfflineCars());
        pointTypeCustom(returnCarGroup.getOnlineCars());
        return returnCarGroup;
    }

    @Override
    public List<CarFrontierData> frontierApi() {
        String json = redisService.get(RedisConstant.FRONTIER_CAR);
        List<CarFrontierData>  treeCarArrayList =new ArrayList<>();
        if (StringUtils.isNotBlank(json)) {
            treeCarArrayList = JSONObject.parseArray(json, CarFrontierData.class);
        }
        return treeCarArrayList;
    }

    //对分组的全量数据进行过滤，在线离线各200，未用100
    private CarGroupFind groupCarsFilter(List<TreeCarFind> treeCars,CarRegionFindVO req) {
        CarGroupFind returnCarGroup =new CarGroupFind();
        List<TreeCarFind> filterCars = new ArrayList<>();
        //在线最多200条、离线最多200条，未用最多100条
        List<TreeCarFind> onlineCars = new ArrayList<>(210);
        List<TreeCarFind> offlineCars = new ArrayList<>(210);

        //初步优化V1.0: 小于500台则直接添加,不做限制
        boolean isMax = treeCars.size() > CarConstant.CAR_MONITOR_MAX ? true : false;
        for (TreeCarFind treeCar : treeCars) {
            Integer online = null;
            if (treeCar.getCarStatus() != null) {
                online = treeCar.getCarStatus().getOnline();
            }
            //在线
            if (online != null && online == 1) {
                if (isMax && onlineCars.size() >= 450) {
                    continue;
                }
                onlineCars.add(treeCar);
            }
            //离线
            if (online != null && online == 0) {
                if (isMax && offlineCars.size() >= 450) {
                    continue;
                }
                offlineCars.add(treeCar);
            }
            Integer totalSize =  onlineCars.size() + offlineCars.size();
            if (totalSize >= 1000) {
                break;
            }
        }
        filterCars.addAll(onlineCars);
        filterCars.addAll(offlineCars);
        //split page
        List<TreeCarFind> subList= filterCars.stream().skip((req.getPageIndex()-1)*req.getPageSize()).limit(req.getPageSize()).
                collect(Collectors.toList());
        List<TreeCarFind> offlineCarsList = offlineCars.stream().skip((req.getPageIndex()-1)*req.getPageSize()).limit(req.getPageSize()).
                collect(Collectors.toList());
        List<TreeCarFind> onlineCarsList = onlineCars.stream().skip((req.getPageIndex()-1)*req.getPageSize()).limit(req.getPageSize()).
                collect(Collectors.toList());

        returnCarGroup.setAllCars(subList);
        returnCarGroup.setOfflineCars(offlineCarsList);
        returnCarGroup.setOnlineCars(onlineCarsList);
        returnCarGroup.setAllCount(filterCars.size());
        returnCarGroup.setOnlineCount(onlineCars.size());
        returnCarGroup.setOfflineCount(offlineCars.size());
        return returnCarGroup;
    }

    /**
     * 根据用户id和分组id查询车辆信息和状态
     *
     * @param mapType
     * @param req
     * @param objectId
     * @param objectType
     * @return
     */
    private List<TreeCarFind> getCarAndStatusByGroupId(Integer mapType,CarRegionFindVO req, Long objectId, Integer objectType) {
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_REGION_LIST);
        String parentLink = null;
        if (req.getSubFlag() != null && req.getSubFlag()) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(objectId);
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        List<TreeCarFind> treeCars = carService.getTreeBySubFlagAndGroupIdPage(req.getSubFlag(), req.getGroupIds(), objectId, versionIdList, parentLink);
        if (CollectionUtils.isEmpty(treeCars)){
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    objectId,
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        List<TreeCarFind> treeCarArrayList =new ArrayList<>();
        if (CollectionUtils.isEmpty(treeCars)) {
            return treeCarArrayList;
        }
        //查询激活设备的在线状态
        List<Long> activeCarIds = treeCars.stream().map(TreeCarFind::getCarId).collect(Collectors.toList());
        Map<Long, CarStatusDto> carStatusMap = carStatusService.getStatusMapByCarIds(activeCarIds, mapType);
        //拼装数据
        for (TreeCarFind treeCar : treeCars) {
            /**设置最后状态*/
            CarStatusDto cs = carStatusMap.get(treeCar.getCarId());
            if (cs != null) {
                treeCar.setCarStatus(cs);
                List<Point> points= GeoUtil.getPoints(req.getPoints());
                boolean inPolygon = PositionUtil.isInPolygon(cs.getLonc(),cs.getLatc(),points);
                if(inPolygon){
                    treeCarArrayList.add(treeCar);
                }
            }
        }
        return treeCarArrayList;
    }

    private void pointTypeCustom(List<TreeCarFind> carGroup) {
        if (carGroup==null) {
            return;
        }
        for (TreeCarFind treeCar : carGroup) {
            if (treeCar.getCarStatus() == null) {
                continue;
            }
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(treeCar.getMachineType(), treeCar.getCarStatus().getPointType());
            if (StringUtils.isNotBlank(pointTypeDes)) {
                treeCar.getCarStatus().setPointTypeDes(pointTypeDes);
            }
        }

    }

    /**
     * 获取单车用户的车辆状态信息
     *
     * @author saiuna
     * @Date: 2021/3/8  11:44
     */
    private CarGroupFind getCarGroupsByAccountCar(Long carId, Integer mapType,CarRegionFindVO carRegionFindVO, Long entId) {
        CarGroupFind carGroups = new CarGroupFind();
        List<TreeCarFind> treeCars = new ArrayList<>();

        // 版本校验
        List<RemoteValidCarVersionRespDto> invalidCars = carFuntionService.validCarVersion(
                new RemoteValidCarVersionReqDto(Collections.singletonList(carId), SaasFunctionIdConstant.SAAS_FUNCTION_REGION_LIST));

        if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(carId)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    entId,
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }

        TreeCarFind treeCar = carService.getTreeByCarIdTreeCarFind(carId);
        if (treeCar == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        /**查询最后状态*/
        List<Long> targetCarIds = new ArrayList<>();
        targetCarIds.add(carId);
        List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(targetCarIds, mapType);
        if (CollectionUtils.isEmpty(carStatuses)) {
            //S13-B需要把GPS定位显示为北斗定位
            pointTypeCustom(carGroups.getAllCars());
            pointTypeCustom(carGroups.getOfflineCars());
            pointTypeCustom(carGroups.getOnlineCars());
            return carGroups;
        }
        treeCar.setCarStatus(carStatuses.get(0));
        List<Point> points= GeoUtil.getPoints(carRegionFindVO.getPoints());
        if(points.size()==4){
            if(carStatuses.get(0).getLonc()>points.get(0).getX() && carStatuses.get(0).getLonc()<points.get(1).getX() && carStatuses.get(0).getLatc() <points.get(0).getY() && carStatuses.get(0).getLatc() > points.get(2).getY()) {
                treeCars.add(treeCar);
                /**判断车辆在线、离线或者未激活状态*/
                if (CollectionUtils.isNotEmpty(carStatuses)) {
                    CarStatusDto carStatus = carStatuses.get(0);
                    if (carStatus.getOnline() == 1) {
                        carGroups.setOnlineCount(1);
                        carGroups.setOnlineCars(treeCars);
                    } else {
                        carGroups.setOfflineCount(1);
                        carGroups.setOfflineCars(treeCars);
                    }
                    carGroups.setAllCount(carGroups.getOfflineCount()+carGroups.getOnlineCount());
                    carGroups.setAllCars(treeCars);
                }
            }
        } else {
            boolean inPolygon = PositionUtil.isInPolygon(carStatuses.get(0).getLonc(),carStatuses.get(0).getLatc(),points);
            if(inPolygon){
                treeCars.add(treeCar);
                /**判断车辆在线、离线或者未激活状态*/
                if (carStatuses.size() > 0) {
                    CarStatusDto carStatus = carStatuses.get(0);
                    if (carStatus.getOnline() == 1) {
                        carGroups.setOnlineCount(1);
                        carGroups.setOnlineCars(treeCars);
                    } else {
                        carGroups.setOfflineCount(1);
                        carGroups.setOfflineCars(treeCars);
                    }
                    carGroups.setAllCount(carGroups.getOfflineCount()+carGroups.getOnlineCount());
                    carGroups.setAllCars(treeCars);
                }
            }
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups.getAllCars());
        pointTypeCustom(carGroups.getOfflineCars());
        pointTypeCustom(carGroups.getOnlineCars());
        return carGroups;
    }
}
