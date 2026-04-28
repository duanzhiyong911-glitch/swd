package com.swd.ljdw.device.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushRuleService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.constant.CarBussinessConstant;
import com.swd.ljdw.device.constant.CarMaintenanceConstant;
import com.swd.ljdw.device.constant.UserMsgConstant;
import com.swd.ljdw.device.convertor.CarMaintenanceConvertor;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.CarMaintenanceExportDto;
import com.swd.ljdw.device.entity.dto.mid.CarMaintenanceListByPageDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.device.entity.dto.req.CarMaintenanceListReqDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.entity.pojo.CarMaintenanceMsg;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchiveLog;
import com.swd.ljdw.device.enums.MaintenanceTypeEnum;
import com.swd.ljdw.device.feign.PositionTotalArchiveLogService;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.feign.PushRuleService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.CarMaintenanceDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 保养记录
 *
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
@Slf4j
@Service("carMaintenanceService")
public class CarMaintenanceServiceImpl implements CarMaintenanceService {

    @Autowired
    private CarMaintenanceDao carMaintenanceDao;
    @Autowired
    @Lazy
    private CarDao carDao;
    @Autowired
    private UserService userService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private PositionTotalArchiveLogService positionTotalArchiveLogService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private AuthService authService;
    @Autowired
    private PushRuleService pushRuleService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private CarFuntionService carFuntionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Resource
    private RemoteUserMsgPushRuleService remoteUserMsgPushRuleService;

    @Resource
    private RedisService redisService;


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @Override
    public List<CarMaintenance> getList(Map<String, Object> params){
        List<CarMaintenance> list = carMaintenanceDao.getList(params);

        List<Long> userIds = list.stream().map(CarMaintenance::getFkId).collect(Collectors.toList());
        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
        Map<Long, String> userIdAndNameMap = userDtoList.stream().collect(Collectors.toMap(UserDto::getUserId, UserDto::getName));

        List<Long> carIds = list.stream().map(CarMaintenance::getCarId).collect(Collectors.toList());
        List<PositionTotalArchive> positionTotalArchives = positionTotalArchiveService.selectByIds(carIds);
        Map<Long, BigDecimal> carIdAndMileageMap = positionTotalArchives.stream().collect(Collectors.toMap(PositionTotalArchive::getCarId, archive -> new BigDecimal(archive.getMileages())));

        list.forEach(val -> {
            val.setName(userIdAndNameMap.get(val.getFkId()));
            val.setMileages(carIdAndMileageMap.get(val.getCarId()));
        });
        return list;
    }

    @Override
    public CarMaintenance getTopByCarId(TokenUser user, Long carId) {
        CarMaintenance carMaintenance = carMaintenanceDao.getTopByCarId(carId);
        if (Objects.isNull(carMaintenance)) {
            Car car = carDao.getByCarId(carId);
            if (Objects.isNull(car)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            RemoteFkIdResDto resourceFkId = userService.getResourceFkId(user.getUserType(), user.getUserId(), user.getEntId());
            carMaintenance = new CarMaintenance();
            carMaintenance.setCarId(carId);
            carMaintenance.setFkId(resourceFkId.getFkId());
            carMaintenance.setFkIdType(resourceFkId.getFkIdType());
            carMaintenance.setMachineName(car.getMachineName());
            carMaintenance.setImei(car.getImei());
        }
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        if (Objects.nonNull(positionTotalArchive) && Objects.nonNull(positionTotalArchive.getMileages()) && !Objects.equals(positionTotalArchive.getMileages(), 0)) {
            // 归档里程不为0
            Integer todayMileage = positionService.getTodayMileage(carId, user.getTimeZone());
            carMaintenance.setMileages(new BigDecimal(positionTotalArchive.getMileages() + todayMileage));
        } else {
            carMaintenance.setMileages(BigDecimal.ZERO);
        }
        return carMaintenance;
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carMaintenanceDao.getListCount(params);
    }

    @Override
    @GlobalTransactional
    public void update(CarMaintenance carMaintenance){

        String utcNowTime = DateTimeUtil.getUTCNowTime();
        //是否有效
        if (carMaintenance.getNextMileage() != null) {
            PositionTotalArchive totalArchive = positionTotalArchiveService.selectById(carMaintenance.getCarId());
            if (totalArchive == null) {
                CarDto car = carDao.getBasebyCarId(carMaintenance.getCarId());
                totalArchive = new PositionTotalArchive(carMaintenance.getCarId(), car.getImei(),
                        0,0,0, utcNowTime, utcNowTime);
                positionTotalArchiveService.insert(totalArchive);
            } else {
                if (carMaintenance.getNextMileage().compareTo(new BigDecimal(totalArchive.getMileages())) <= 0) {
                    throw new BaseException(ErrorTranslateCode.CARMAINTENANCE_MILEAGE_ERROR);
                }
            }
        }
        //下次保养时间必须大于当前时间
        if (StringUtil.isNotBlank(carMaintenance.getNextTime())) {
            Boolean isBefore = DateTimeUtil.compare_date(carMaintenance.getNextTime(), utcNowTime);
            if (isBefore) {
                throw new BaseException(ErrorTranslateCode.CARMAINTENANCE_TIME_ERROR);
            }
        }

        if (StringUtil.isNotBlank(carMaintenance.getRemark())) {
            String remark = carMaintenance.getRemark().trim();
            if (remark.length() > 250) {
                remark = remark.substring(0, 250);
            }
            carMaintenance.setRemark(remark);
        }
        carMaintenance.setUpdateTime(utcNowTime);
        carMaintenance.setInvalid(Boolean.FALSE);
        //清除状态，简单点
        carMaintenance.setState("");
        carMaintenance.setNotice(carMaintenance.getNotice() == null ? Boolean.FALSE : carMaintenance.getNotice());
        carMaintenance.setDisable(Boolean.FALSE.equals(carMaintenance.getNotice()) ? Boolean.TRUE : Boolean.FALSE);
        carMaintenance.setType(carMaintenance.getType());
        carMaintenance.setNextTime(Objects.equals(carMaintenance.getType(), MaintenanceTypeEnum.MILEAGE.getType()) ? null : carMaintenance.getNextTime());
        carMaintenance.setNextMileage(Objects.equals(carMaintenance.getType(), MaintenanceTypeEnum.DATE.getType()) ? null : carMaintenance.getNextMileage());
        carMaintenanceDao.update(carMaintenance);
    }

    @Override
    public CarMaintenance selectById(Long maintenanceId){
        CarMaintenance carMaintenance = carMaintenanceDao.selectById(maintenanceId);
        if (Objects.isNull(carMaintenance)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Pair<String, String> userName = getUserName(carMaintenance.getFkId(), carMaintenance.getFkIdType());
        carMaintenance.setUserName(userName.getFirst());
        carMaintenance.setName(userName.getSecond());
        return carMaintenance;
    }

    @Override
    @GlobalTransactional
    public void insert(CarMaintenance carMaintenance){
        CarDto basebyCarIdDto = carDao.getBasebyCarId(carMaintenance.getCarId());
        if (basebyCarIdDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        String utcNowTime = DateTimeUtil.getUTCNowTime();
        //添加对应的记录
        PositionTotalArchive totalArchive = positionTotalArchiveService.selectById(carMaintenance.getCarId());
        if (totalArchive == null) {
            totalArchive = new PositionTotalArchive(carMaintenance.getCarId(),basebyCarIdDto.getImei(),
                    0,0,0, utcNowTime, utcNowTime);
            positionTotalArchiveService.insert(totalArchive);
        }
        if (StringUtil.isNotBlank(carMaintenance.getRemark())) {
            String remark = carMaintenance.getRemark().trim();
            if (remark.length() > 250) {
                remark = remark.substring(0, 250);
            }
            carMaintenance.setRemark(remark);
        } else {
            carMaintenance.setRemark("");
        }
        carMaintenance.setMachineName(basebyCarIdDto.getMachineName());
        carMaintenance.setUpdateTime(utcNowTime);
        carMaintenance.setCreateTime(utcNowTime);
        carMaintenance.setImei(basebyCarIdDto.getImei());
        carMaintenance.setNotice(carMaintenance.getNotice() == null ? Boolean.FALSE : carMaintenance.getNotice());
        carMaintenance.setDisable(Boolean.FALSE.equals(carMaintenance.getNotice()) ? Boolean.TRUE : Boolean.FALSE);
        carMaintenance.setState("");
        carMaintenance.setType(carMaintenance.getType() == null ? MaintenanceTypeEnum.COMBINED.getType() : carMaintenance.getType());
        carMaintenance.setPushEndUser(carMaintenance.getPushEndUser() == null ? 1 : carMaintenance.getPushEndUser());
        carMaintenanceDao.insert(carMaintenance);
    }

    @Override
    public void removeById(Long maintenanceId){
        carMaintenanceDao.removeByIds(maintenanceId);
    }

    @Override
    public void banBatch(List<Long> carIds, Boolean disable, Long userId, Integer userType) {
        Map<String, Object> map = new HashMap<>();
        map.put("maintenanceIds", StringUtil.getCollectToString(carIds));
        map.put("disable", disable);
        map.put("fkId", userId);
        map.put("fkType", userType);
        carMaintenanceDao.banBatch(map);
    }

    @Override
    public CarMaintenance getByCarId(Long carId) {
        Map<String, Object> map = new HashMap<>();
        map.put("carId", carId);
        CarMaintenance carMaintenance = carMaintenanceDao.getByCarId(map);
        Car car = carDao.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long userId = car.getUserId();
        UserDto userDto = userService.getByUserId(userId);
        carMaintenance.setCarId(carId);
        carMaintenance.setImei(car.getImei());
        carMaintenance.setMachineName(car.getMachineName());
        carMaintenance.setFkId(userDto.getUserId());
        carMaintenance.setFkIdType(userDto.getUserType());
        carMaintenance.setName(userDto.getName());
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        carMaintenance.setMileages(Objects.nonNull(positionTotalArchive) ? new BigDecimal(positionTotalArchive.getMileages()) : BigDecimal.ZERO);
        return carMaintenance;
    }

    @Override
    public void editTotalMileage(Long carId, Integer mileage, TokenUser user) {
        authService.checkDeviceAuth(user, carId);
        Car car = carDao.getByCarId(carId);
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        /**
         * 归档的总里程不包含今日，避免第二日重复累加
         * */
        Integer todayMileages = positionService.getTodayMileage(carId, user.getTimeZone());
        if(todayMileages > mileage){
            throw new BaseException(ErrorTranslateCode.TODAY_MILEAGES_ERROR);
        }
        mileage = mileage - todayMileages;
        PositionTotalArchive totalArchive = positionTotalArchiveService.selectById(carId);
        if (totalArchive == null) {
            totalArchive = new PositionTotalArchive(car.getCarId(), car.getImei(),
                    mileage, 0, 0, utcNowTime, utcNowTime);
            positionTotalArchiveService.insert(totalArchive);
        } else {
            totalArchive = BeanUtil.copyToEntity(totalArchive, PositionTotalArchive.class);
            totalArchive.setMileages(mileage);
            totalArchive.setCreateTime(utcNowTime);
            totalArchive.setUpdateTime(utcNowTime);
            positionTotalArchiveService.insert(totalArchive);
        }
        // 添加总里程修改日志
        PositionTotalArchiveLog log = BeanUtil.copyToEntity(totalArchive, PositionTotalArchiveLog.class);
        positionTotalArchiveLogService.insert(log);
    }

    @Override
    public Integer getMileage(TokenUser user, Long carId) {
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        if (Objects.isNull(positionTotalArchive)
                || Objects.equals(positionTotalArchive.getMileages(), 0)) {
            return 0;
        }
        Integer todayMileage = positionService.getTodayMileage(carId, user.getTimeZone());
        return positionTotalArchive.getMileages() + todayMileage;
    }

    @Override
    public IPage<CarMaintenance> listByPage(TokenUser tokenUser, CarMaintenanceListReqDto reqDto) {
        if (Objects.nonNull(reqDto.getCarId())) {
            authService.checkDeviceAuth(tokenUser, reqDto.getCarId());
        }
        CarMaintenanceListByPageDto carMaintenanceListByPageDto = CarMaintenanceConvertor.INSTANCE.listByPageReqDtoToCarMaintenanceListByPageDto(reqDto);

        List<Long> fkIdList;
        if (Objects.nonNull(carMaintenanceListByPageDto.getFkId())) {
            fkIdList = Collections.singletonList(carMaintenanceListByPageDto.getFkId());
        } else {
            fkIdList = getFkIdList(tokenUser);
            RemoteEnterprise enterprise = remoteEnterpriseService.getEnterpriseByEntId(tokenUser.getEntId()).getData();
            carMaintenanceListByPageDto.setParentLink(enterprise.getParentLink());
        }
        Page<CarMaintenance> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        if (CollectionUtils.isEmpty(fkIdList)) {
            return page;
        }
        RemoteFkIdResDto resourceFkId = userService.getResourceFkId(tokenUser.getUserType(), tokenUser.getUserId(), tokenUser.getEntId());
        IPage<CarMaintenance> carMaintenanceIPage = listByPage(page, carMaintenanceListByPageDto, resourceFkId.getFkIdType(), fkIdList);
        for (CarMaintenance record : carMaintenanceIPage.getRecords()) {
            checkMaintenanceStatus(record);
        }
        return carMaintenanceIPage;
    }

    private IPage<CarMaintenance> listByPage(Page<CarMaintenance> page, CarMaintenanceListByPageDto carMaintenanceListByPageDto, Integer fkIdType, List<Long> fkIdList) {
        switch (fkIdType) {
            case FkIdType.ENT:
            case FkIdType.DEPT:
                return carMaintenanceDao.listByPageForEnt(page, carMaintenanceListByPageDto, fkIdList);
            case FkIdType.EMPLOYEE:
            case FkIdType.DEVICE:
                return carMaintenanceDao.listByPageForDevice(page, carMaintenanceListByPageDto, fkIdList);
            case FkIdType.CLIENT_USER:
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<Long> getFkIdList(TokenUser tokenUser) {
        Integer userType = tokenUser.getUserType();
        List<Long> fkIdList;
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
                fkIdList = getFkIdListForSaas(tokenUser);
                break;
            case UserConstant.USER_TYPE_CAR:
                fkIdList = getFkIdListForCar(tokenUser);
                break;
            case UserConstant.USER_TYPE_CLIENT:
                fkIdList = getFkIdListForClient(tokenUser);
                break;
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return fkIdList;
    }

    private List<Long> getFkIdListForClient(TokenUser tokenUser) {
        return Collections.singletonList(tokenUser.getUserId());
    }

    private List<Long> getFkIdListForCar(TokenUser tokenUser) {
        return Collections.singletonList(tokenUser.getUserId());
    }

    private List<Long> getFkIdListForSaas(TokenUser tokenUser) {
        DataPermissions dataPermissions = userService.getDataPermissions(tokenUser, true);
        Integer type = tokenUser.getEntType();
        List<Long> fkIdList;
        if (EntType.DISTRIBUTOR.isMatch(type) || EntType.SERVICE_PROVIDER.isMatch(type) || EntType.COMMON_USER.isMatch(type) || EntType.GOVERNMENT_ENTERPRISE.isMatch(type)) {
            fkIdList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(dataPermissions.getEntIds())) {
                fkIdList.addAll(dataPermissions.getEntIds());
            }
            fkIdList.add(tokenUser.getEntId());
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return fkIdList;
    }

    private void checkMaintenanceStatus(CarMaintenance maintenance) {
        //判断保养状态
        if (StringUtil.isNotBlank(maintenance.getState())) {
            //判断是否禁用
            if (CarMaintenanceConstant.NOT_DISABLE.equals(maintenance.getDisable())) {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.WARNED_STATUS);
            } else {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.EXPIRED_STATUS);
            }
        } else {
            //判断是否禁用
            if (CarMaintenanceConstant.NOT_DISABLE.equals(maintenance.getDisable())) {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.ENABLE_STATUS);
            } else {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.CLOSE_STATUS);
            }
        }
    }

    @Override
    public void save(TokenUser user, CarMaintenance carMaintenance) {
        checkTimeAndMileage(carMaintenance);
        authService.checkDeviceAuth(user, carMaintenance.getCarId());
        RemoteFkIdResDto resourceFkId = userService.getResourceFkId(user.getUserType(), user.getUserId(), user.getEntId());
        carMaintenance.setFkIdType(resourceFkId.getFkIdType());
        carMaintenance.setFkId(resourceFkId.getFkId());
        if (StringUtil.isBlank(carMaintenance.getNextTime())) {
            carMaintenance.setNextTime(null);
        }
        insert(carMaintenance);
    }

    @Override
    public IPage<CarMaintenance> listByPageWithMileages(TokenUser tokenUser, CarMaintenanceListReqDto reqDto) {
        IPage<CarMaintenance> resPage = listByPage(tokenUser, reqDto);
        List<CarMaintenance> list = resPage.getRecords();
        if (CollectionUtils.isNotEmpty(list)) {
            List<Long> carIds = list.stream().map(CarMaintenance::getCarId).collect(Collectors.toList());
            RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
            remoteValidCarVersionReqDto.setCarIds(carIds);
            remoteValidCarVersionReqDto.setFunctionId(1018L);
            carIds = carFuntionService.filterCarVersion(remoteValidCarVersionReqDto);
            if (org.apache.commons.collections4.CollectionUtils.isEmpty(carIds)){
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        tokenUser.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            List<PositionTotalArchive> positionTotalArchives = positionTotalArchiveService.selectByIds(carIds);
            Map<Long, BigDecimal> mileagesMap = positionTotalArchives.stream().collect(Collectors.toMap(PositionTotalArchive::getCarId, archive -> new BigDecimal(archive.getMileages())));
            for (CarMaintenance maintenance : list) {
                maintenance.setMileages(mileagesMap.get(maintenance.getCarId()));
            }
        }
        return resPage;
    }

    @Override
    public void export(TokenUser tokenUser, CarMaintenanceListReqDto reqDto, HttpServletResponse response) {
        ServletOutputStream outputStream;
        try {
            EasyExcelUtils.prepareExcelResponse(response);
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }

        if (Objects.nonNull(reqDto.getCarId())) {
            authService.checkDeviceAuth(tokenUser, reqDto.getCarId());
        }

        CarMaintenanceListByPageDto carMaintenanceListByPageDto = CarMaintenanceConvertor.INSTANCE.listByPageReqDtoToCarMaintenanceListByPageDto(reqDto);

        long current = 1;
        long maxPage = 0;
        Page<CarMaintenance> page = Page.of(1, BatchLimitConstant.MAX_COUNT_500);
        IPage<CarMaintenance> resPage;
        Map<String/* fkId + ":" + fkIdType */, String/* ownerName */> ownerMap = new HashMap<>();
        ExcelWriter excelWriter = null;
        List<Long> fkIdList;
        if (Objects.nonNull(carMaintenanceListByPageDto.getFkId())) {
            fkIdList = Collections.singletonList(carMaintenanceListByPageDto.getFkId());
        } else {
            fkIdList = getFkIdList(tokenUser);
            RemoteEnterprise enterprise = remoteEnterpriseService.getEnterpriseByEntId(tokenUser.getEntId()).getData();
            carMaintenanceListByPageDto.setParentLink(enterprise.getParentLink());
        }
        if (CollectionUtils.isEmpty(fkIdList)) {
            return;
        }

        RemoteFkIdResDto resourceFkId = userService.getResourceFkId(tokenUser.getUserType(), tokenUser.getUserId(), tokenUser.getEntId());
        try {
            String mileageUnit = MileageConstant.PREFENCE_KM.equals(tokenUser.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
            excelWriter = EasyExcel.write(outputStream)
                    .head(excelHeaderBuilderService.getCarMaintenanceTableHeaders(tokenUser, mileageUnit))
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            do {
                page = page.setCurrent(current++);
                resPage = listByPage(page, carMaintenanceListByPageDto, resourceFkId.getFkIdType(), fkIdList);
                List<CarMaintenance> carMaintenanceList = resPage.getRecords();
                if (CollectionUtils.isNotEmpty(carMaintenanceList)) {
                    List<Long> carIds = carMaintenanceList.stream().map(CarMaintenance::getCarId).collect(Collectors.toList());
                    RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
                    remoteValidCarVersionReqDto.setCarIds(carIds);
                    remoteValidCarVersionReqDto.setFunctionId(1018L);
                    carIds = carFuntionService.filterCarVersion(remoteValidCarVersionReqDto);
                    if (CollectionUtils.isEmpty(carIds)) {
                        continue;
                    }
                    // 暂不考虑同一台设备分不同批次查询，里程变化的问题
                    List<PositionTotalArchive> positionTotalArchives = positionTotalArchiveService.selectByIds(carIds);
                    Map<Long, BigDecimal> mileagesMap = positionTotalArchives.stream().collect(Collectors.toMap(PositionTotalArchive::getCarId, archive -> new BigDecimal(archive.getMileages())));
                    List<CarMaintenanceExportDto> list = new ArrayList<>(carMaintenanceList.size());
                    for (CarMaintenance record : carMaintenanceList) {
                        CarMaintenanceExportDto exportDto = CarMaintenanceConvertor.INSTANCE.toCarMaintenanceExportDto(record);
                        exportDto.setOwner(ownerMap.computeIfAbsent(record.getFkId() + ":"+ record.getFkIdType(), key -> getOwnerName(record.getFkId(), record.getFkIdType())));
                        boolean isMiPreference = Objects.equals(tokenUser.getMileageUnit(), Preference.Mileage.MI);
                        BigDecimal mileage = mileagesMap.get(record.getCarId());
                        exportDto.setMileages(isMiPreference ? MileageUtil.m2mi(mileage) : MileageUtil.m2km(mileage));
                        BigDecimal nextMileage = record.getNextMileage();
                        exportDto.setNextMileages(isMiPreference ? MileageUtil.m2mi(nextMileage) : MileageUtil.m2km(nextMileage));
                        exportDto.setCreateTime(DateTimeUtil.convertUtc0ToLocalTime(record.getCreateTime(), tokenUser.getTimeZone(), tokenUser.getTimeScale()));
                        exportDto.setUpdateTime(DateTimeUtil.convertUtc0ToLocalTime(record.getUpdateTime(), tokenUser.getTimeZone(), tokenUser.getTimeScale()));
                        list.add(exportDto);
                    }
                    excelWriter.write(list, writeSheet);
                }

                if (maxPage == 0) {
                    maxPage = PageUtils.getMaxPage(resPage.getTotal(), BatchLimitConstant.MAX_COUNT_500);
                    page.setSearchCount(false);
                }
            } while (current <= maxPage);
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    @Override
    public void updateForJob(CarMaintenance maintenance) {
        carMaintenanceDao.updateForJob(maintenance);
    }

    @Override
    public void handlePushCarMaintenanceEmail(List<CarMaintenanceMsg> maintenanceMsgs){
        if (org.springframework.util.CollectionUtils.isEmpty(maintenanceMsgs)) {
            return;
        }

        for (CarMaintenanceMsg maintenance : maintenanceMsgs) {
            Long fkId = maintenance.getFkId();
            Integer fkIdType = maintenance.getFkIdType();
            String ruleKey = String.format("%s.%d:%d", "carMaintenanceMsg", fkIdType, fkId);
            UserMsgPushRuleDto pushRule;

            String pushRuleJson = redisService.get(ruleKey);
            if (Objects.nonNull(pushRuleJson)) {
                pushRule = JSON.parseObject(pushRuleJson, UserMsgPushRuleDto.class);
            } else {
                //替换使用用户消息推送规则UserMsgPushRuleDto
                JsonResult<UserMsgPushRuleDto> jsonResult = remoteUserMsgPushRuleService.getUserMsgPush(fkId, fkIdType);
                pushRule = Optional.ofNullable(jsonResult).map(JsonResult::getData).orElse(null);
                if (pushRule == null) {
                    log.warn("fkId: {}, fkIdType: {}, 车俩名称 为 {}， 未设置邮箱或已禁用邮箱推送", fkId, fkIdType, maintenance.getMachineName());
                    continue;
                }
                if (Objects.nonNull(pushRule.getEmailAddress())) {
                    log.info("里程保养 推送邮箱配置 fkId：{} fkIdType：{} pushRule：{}", fkId, fkIdType, JSON.toJSONString(pushRule));
                    redisService.add(ruleKey, JSON.toJSONString(pushRule), 3600);
                }
            }

            String recipients = pushRule.getEmailAddress();
            //推送收件人
            if (StringUtil.isBlank(recipients)) {
                log.warn("fkId:{}, fkIdType: {}, 未设置收件人，不进行邮件推送", fkId, fkIdType);
                continue;
            }
            List<String> emails = StrUtil.split(recipients, ",");
            for (String email : emails) {
                Integer state   = maintenance.getState();
                String  context = UserMsgConstant.getCarMaintenaceMsg(state, pushRule.getLang());
                String  title   = "[" + maintenance.getMachineName() + "] " + UserMsgConstant.getMaintenaceTitle(state, pushRule.getLang());
                context = context.replace("[device]", maintenance.getMachineName());
                if (state == CarBussinessConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode()) {
                    BigDecimal nextMileage = new BigDecimal(maintenance.getNextMileage()).divide(BigDecimal.valueOf(1000), 1, RoundingMode.HALF_UP);
                    context = context.replace("[mileages]", nextMileage.toString());
                } else {
                    BigDecimal mileages = new BigDecimal(maintenance.getMileages()).divide(BigDecimal.valueOf(1000), 1, RoundingMode.HALF_UP);
                    context = context.replace("[mileages]", mileages.toString());
                }

                if (state == CarBussinessConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode() || state == CarBussinessConstant.MileageMaintenanceEnum.TIME_UP.getCode()) {
                    context = context.replace("[nextTime]", maintenance.getNextTime());
                }
                EmailPushDto emailPushDto = new EmailPushDto(title, context, email, EmailChannelConstant.COMMON);
                mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
            }
        }
    }

    private Pair<String, String> getUserName(Long fkId, Integer fkIdType) {
        switch (fkIdType) {
            case FkIdType.EMPLOYEE:
                RemoteEmployeeBriefInfoDto employee = userService.getEmployee(fkId);
                return Pair.of(Objects.nonNull(employee) ? employee.getUserName() : StringUtils.EMPTY, Objects.nonNull(employee) ? employee.getNickName() : StringUtils.EMPTY);
            case FkIdType.CLIENT_USER:
                RemoteClientUserVo clientUser = userService.getClientUser(fkId);
                return Pair.of(Objects.nonNull(clientUser) ? clientUser.getUserName() : StringUtils.EMPTY, Objects.nonNull(clientUser) ? clientUser.getNickName() : StringUtils.EMPTY);
            default:
                return Pair.of(StringUtils.EMPTY, StringUtils.EMPTY);
        }
    }

    private String getOwnerName(Long fkId, Integer fkIdType) {
        switch (fkIdType) {
            case FkIdType.ENT:
                RemoteEnterpriseBriefInfoDto enterprise = userService.getEnterpriseById(fkId);
                return Objects.nonNull(enterprise) ? enterprise.getEntName() : StringUtils.EMPTY;
            case FkIdType.DEPT:
                RemoteDepartmentDto department = userService.getDepartment(fkId);
                return Objects.nonNull(department) ? department.getDeptName() : StringUtils.EMPTY;
            case FkIdType.EMPLOYEE:
                RemoteEmployeeBriefInfoDto employee = userService.getEmployee(fkId);
                return Objects.nonNull(employee) ? employee.getUserName() : StringUtils.EMPTY;
            case FkIdType.DEVICE:
                CarDto car = carService.getByCarId(fkId);
                return Objects.nonNull(car) ? car.getMachineName() : StringUtils.EMPTY;
            case FkIdType.CLIENT_USER:
                RemoteClientUserVo clientUser = userService.getClientUser(fkId);
                return Objects.nonNull(clientUser) ? clientUser.getUserName() : StringUtils.EMPTY;
            default:
                return StringUtils.EMPTY;
        }
    }

    /**
     * 校验计划时间和计划里程
     */
    private void checkTimeAndMileage(CarMaintenance carMaintenance) {
        if (carMaintenance.getNextMileage() != null && (carMaintenance.getNextMileage().compareTo(BigDecimal.ZERO) < 0 || carMaintenance.getNextMileage().compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        //计划时间判断
        if (StringUtil.isNotBlank(carMaintenance.getNextTime())) {
            Boolean isBefore = DateTimeUtil.compare_date(carMaintenance.getNextTime(), DateTimeUtil.getUTCNowTime());
            if (isBefore) {
                throw new BaseException(ErrorTranslateCode.CARMAINTENANCE_TIME_ERROR);
            }
        }
        // 计划里程值
        if (carMaintenance.getNextMileage() != null) {
            PositionTotalArchive totalArchive = positionTotalArchiveService.selectById(carMaintenance.getCarId());
            if (Objects.nonNull(totalArchive) && carMaintenance.getNextMileage().compareTo(new BigDecimal(totalArchive.getMileages())) <= 0) {
                throw new BaseException(ErrorTranslateCode.CARMAINTENANCE_MILEAGE_ERROR);
            }
        }
    }

    @Override
    public List<CarMaintenance> getEffectiveMiantenanc(TimeRangePageDto page) {
        Map<String, Object> map = new HashMap<>();
        map.put("pageSize", page.getPageSize());
        map.put("offset", page.getOffset());
        List<CarMaintenance> carMaintenanceList = carMaintenanceDao.getEffectiveMaintenance(map);
        if (CollectionUtils.isNotEmpty(carMaintenanceList)) {
            List<Long> carIds = carMaintenanceList.stream()
                    .map(CarMaintenance::getCarId)
                    .collect(Collectors.toList());
            List<PositionTotalArchive> positionTotalArchives = positionTotalArchiveService.selectByIds(carIds);
            Map<Long, BigDecimal> carIdAndMileageMap = positionTotalArchives.stream()
                    .collect(Collectors.toMap(PositionTotalArchive::getCarId, archive -> new BigDecimal(archive.getMileages())));
            carMaintenanceList.forEach(val -> val.setMileages(carIdAndMileageMap.get(val.getCarId())));
        }
        return carMaintenanceList;
    }

}