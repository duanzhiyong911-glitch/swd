package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchVO;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.pojo.location.mileage.MileageData;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.*;
import com.swd.ljdw.user.constant.PlatformConstant;
import com.swd.ljdw.user.constant.translate.PunchExportTranslate;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.mapper.core.DriverDao;
import com.swd.ljdw.user.mapper.core.DriverPunchDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.user.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Description 司机打卡serviceImpl
 * @Author ZCone
 * @Since 2023/6/21 15:51
 */
@Slf4j
@Service
public class DriverPunchServiceImpl extends ServiceImpl<DriverPunchDao, DriverPunch> implements DriverPunchService {

    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private DriverDao driverDao;
    @Autowired
    private DriverPunchDao driverPunchDao;
    @Autowired
    private CarService carService;
    @Autowired
    private VersionService versionService;
    @Autowired
    @Qualifier("coreSqlSessionFactory")
    private SqlSessionFactory coreSqlSessionFactory;
    
    private static final Integer DRIVER_PUNCH_PAGE_SIZE = 5000;
    
    @Value("${exportLimitation.driverPunchCount}")
    public int driverPunchCount;
    
    @Value("${exportLimitation.punchStaCount}")
    public int punchStaCount;
    @Autowired
    private LanguageTransService languageTransService;


    @Override
    public JsonResult<List<DriverPunchVO>> punchDetail(DriverPunchDTO reqDto, TokenUser user) {
        reqDto.setCarId(UserUtils.singleDevice(user)?user.getUserId():reqDto.getCarId());
        
        checkFunction(reqDto, user, reqDto.getCarId(), reqDto.getIsChild(), reqDto.getEntId());
        Integer mapType = Objects.nonNull(reqDto.getMapType()) ? reqDto.getMapType() : MapConstant.MAP_BAIDU;
        reqDto.setOffset((reqDto.getPageIndex() - 1) * reqDto.getPageSize());
        Integer total = baseMapper.getDetailExportCount(reqDto);
        if (total == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        List<DriverPunch> records = baseMapper.getDetailExportList(reqDto);
        return JsonResponseUtil.succ(calibrateLonLatToVo(records, mapType), total, reqDto.getPageIndex(), reqDto.getPageSize());
    }
    
    @Override
    public List<DriverPunchVO> punchDetailByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType) {
        mapType = Objects.nonNull(mapType) ? mapType : MapConstant.MAP_BAIDU;
        LambdaQueryWrapper<DriverPunch> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DriverPunch::getId, DriverPunch::getDriverName, DriverPunch::getCardNumber, DriverPunch::getMachineName, DriverPunch::getBelongName
                ,DriverPunch::getPunchTime, DriverPunch::getPunchLon, DriverPunch::getPunchLat);
        wrapper.in(DriverPunch::getCarId, carIdList);
        if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
            wrapper.gt(DriverPunch::getPunchTime, startTime);
            wrapper.lt(DriverPunch::getPunchTime, endTime);
        }
        wrapper.orderByDesc(DriverPunch::getPunchTime);
        List<DriverPunch> driverPunches = baseMapper.selectList(wrapper);
        return calibrateLonLatToVo(driverPunches, mapType);
    }

    /**
     * 打卡明细查询条件
     *
     * @param user
     * @param driverPunchDTO 司机打卡DTO
     * @return LambdaQueryWrapper<DriverPunch>
     */
    private LambdaQueryWrapper<DriverPunch> punchDetailQueryCondition(TokenUser user, DriverPunchDTO driverPunchDTO) {
        LambdaQueryWrapper<DriverPunch> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(driverPunchDTO.getDriverId())) {
            wrapper.eq(DriverPunch::getDriverId, driverPunchDTO.getDriverId());
        }
        if (Objects.nonNull(driverPunchDTO.getDriverName())) {
            wrapper.like(DriverPunch::getDriverName, driverPunchDTO.getDriverName());
        }
        if (Objects.nonNull(driverPunchDTO.getCardNumber())) {
            wrapper.eq(DriverPunch::getCardNumber, driverPunchDTO.getCardNumber());
        }
        if (Objects.nonNull(driverPunchDTO.getCarId())) {
//            if (!carFunctionService.checkCarVersion(driverPunchDTO.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD)) {
//                throwExp(user);
//            }
            wrapper.eq(DriverPunch::getCarId, driverPunchDTO.getCarId());
        } else {
            // 版本校验
//            wrapper.in(DriverPunch::getCarId, getCarIdByFunction(user, driverPunchDTO.getEntId()));
            Long entId = driverPunchDTO.getEntId();
            List<Long> entIds = new ArrayList<>();
            if (Objects.nonNull(entId)) {
                entIds = driverPunchDTO.getIsChild() == 1?enterpriseService.getEntIdListByUser(user, entId, true):Lists.newArrayList(entId);
            }
            wrapper.in(DriverPunch::getEntId, entIds);
        }
        if (Objects.nonNull(driverPunchDTO.getMachineName())) {
            wrapper.like(DriverPunch::getMachineName, driverPunchDTO.getMachineName());
        }
        if (Objects.nonNull(driverPunchDTO.getBelongName())) {
            wrapper.like(DriverPunch::getBelongName, driverPunchDTO.getBelongName());
        }
        if (Objects.nonNull(driverPunchDTO.getStartTime()) && Objects.nonNull(driverPunchDTO.getEndTime())) {
            wrapper.gt(DriverPunch::getPunchTime, driverPunchDTO.getStartTime());
            wrapper.lt(DriverPunch::getPunchTime, driverPunchDTO.getEndTime());
        }
        wrapper.orderByDesc(DriverPunch::getPunchTime);
        return wrapper;
    }
    
    private List<Long> getCarIdByFunction(TokenUser user, Long entId, Integer isChild) {
        entId = entId == null ? user.getEntId() : entId;
        isChild = isChild == null ? 0 : isChild;
        List<com.swd.ljdw.api.pojo.location.third.CarDto> data = carFunctionService.listCarByVersionByActive(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD, entId, isChild, null, true, null).getData();
        if (CollUtil.isEmpty(data)) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        return data.stream().map(com.swd.ljdw.api.pojo.location.third.CarDto::getCarId).collect(Collectors.toList());
    }
    
    private List<DriverPunchVO> calibrateLonLatToVo(List<DriverPunch> driverPunches, Integer mapType) {
        List<DriverPunchVO> driverPunchVOS = new ArrayList<>();
        for (DriverPunch driverPunch : driverPunches) {
            DriverPunchVO driverPunchVO = BeanUtil.copyToEntity(driverPunch, DriverPunchVO.class);
            if (Objects.nonNull(driverPunch.getPunchLon()) && Objects.nonNull(driverPunch.getPunchLat())) {
                Point point = calibrateService.calibrateOffSet(driverPunch.getPunchLon(), driverPunch.getPunchLat(), mapType);
                driverPunchVO.setPunchLonc(point.getX());
                driverPunchVO.setPunchLatc(point.getY());
            }
            driverPunchVOS.add(driverPunchVO);
        }
        return driverPunchVOS;
    }

    @Override
    public void punchDetailExport(DriverPunchDTO driverPunchDTO, TokenUser user, HttpServletResponse response) {
        Integer mapType = Objects.nonNull(driverPunchDTO.getMapType()) ? driverPunchDTO.getMapType() : MapConstant.MAP_BAIDU;
        // Excel表头
        String tableHeaders = excelHeaderBuilderService.getPunchDetailTableHeaders(user);
        // 导出标题,国际化
        String lang = user.getLang().toUpperCase();
        checkFunction(driverPunchDTO, user, driverPunchDTO.getCarId(), driverPunchDTO.getIsChild(), driverPunchDTO.getEntId());
        
        Integer detailCount = baseMapper.getDetailExportCount(driverPunchDTO);
        List<List<String>> result = new ArrayList<>();
        // 分页查询
        int xh = 1;
        for (int i = 0; i <= detailCount / DRIVER_PUNCH_PAGE_SIZE; i++) {
            driverPunchDTO.setOffset(i * DRIVER_PUNCH_PAGE_SIZE);
            driverPunchDTO.setPageSize(DRIVER_PUNCH_PAGE_SIZE);
            List<DriverPunch> driverPunches = baseMapper.getDetailExportList(driverPunchDTO);
            List<DriverPunchVO> driverPunchVOS = calibrateLonLatToVo(driverPunches, mapType);
            xh = this.fillResult(xh, user, driverPunchVOS, lang, result);
        }
        
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    /**
     * 新的流式查询+导出
     * @param driverPunchDTO
     * @param user
     * @param response
     */
    @Override
    public void punchDetailExportCursor(DriverPunchDTO driverPunchDTO, TokenUser user, HttpServletResponse response) {
        Integer mapType = Objects.nonNull(driverPunchDTO.getMapType()) ? driverPunchDTO.getMapType() : MapConstant.MAP_BAIDU;
        driverPunchDTO.setPageSize(driverPunchCount);
        
        // Excel表头
        String tableHeaders = excelHeaderBuilderService.getPunchDetailTableHeaders(user);
        // 导出标题,国际化
        String lang = user.getLang().toUpperCase();
        checkFunction(driverPunchDTO, user, driverPunchDTO.getCarId(), driverPunchDTO.getIsChild(), driverPunchDTO.getEntId());
        
        AtomicInteger xh = new AtomicInteger(1);
        
        // 手动开启事务，自动关闭连接
        try (SqlSession sqlSession = coreSqlSessionFactory.openSession()){
            long startTime = System.currentTimeMillis();
            Integer count = driverPunchDao.countDetailExportCursor(driverPunchDTO);
            if (Objects.nonNull(count) && count > BatchLimitConstant.MAX_COUNT_10000){
                throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
            }
            Cursor<DriverPunch> driverPunches = sqlSession.getMapper(DriverPunchDao.class).getDetailExportCursor(driverPunchDTO);
            long endTime = System.currentTimeMillis();
            ExportExcelUtils.exportExcelByStream(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), driverPunches, (driverPunch) -> {
                List<String> items = new ArrayList<>();
                items.add(String.valueOf(xh.getAndIncrement()));
                items.add(Optional.ofNullable(driverPunch.getDriverName()).orElse("unknown"));
                items.add(Optional.ofNullable(driverPunch.getCardNumber()).orElse("-"));
                items.add(Optional.ofNullable(driverPunch.getMachineName()).orElse(""));
                items.add(driverPunch.getBelongName());
                items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(driverPunch.getPunchTime()), user.getTimeZone(), user.getTimeScale()));
                if (Objects.nonNull(driverPunch.getPunchLon()) && Objects.nonNull(driverPunch.getPunchLat())) {
                    Coordinate coordinate = calibrateService.calCoordinate(driverPunch.getPunchLat(), driverPunch.getPunchLon(), mapType);
                    String address = lang.contains("CN")
                            ? PlatformConstant.interiorURL + PlatformConstant.latStr + coordinate.getLatc() + "&" + PlatformConstant.lngStr + coordinate.getLonc()
                            : PlatformConstant.foreignURL + coordinate.getLatc() + "," + coordinate.getLonc();
                    items.add(address);
                }
                return items;
            });
            LogUtil.info("流式查询准备用时:{}", endTime - startTime);
            // 提交事务
            sqlSession.commit();
            
        } catch (Exception e) {
            LogUtil.info("导出失败:{}", e);
        }
        
    }
    
    private Integer fillResult(int xh, TokenUser user, List<DriverPunchVO> driverPunchVOS, String lang, List<List<String>> result) {
        List<String> items;
        for (DriverPunchVO driverPunchVO : driverPunchVOS) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(Optional.ofNullable(driverPunchVO.getDriverName()).orElse("unknown"));
            items.add(Optional.ofNullable(driverPunchVO.getCardNumber()).orElse("-"));
            items.add(Optional.ofNullable(driverPunchVO.getMachineName()).orElse(""));
            items.add(driverPunchVO.getBelongName());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(driverPunchVO.getPunchTime()), user.getTimeZone(), user.getTimeScale()));
            String address = PlatformConstant.foreignURL + driverPunchVO.getPunchLatc() + "," + driverPunchVO.getPunchLonc();
            if (lang.contains("CN")) {
                address = PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchVO.getPunchLatc() + "&" + PlatformConstant.lngStr + driverPunchVO.getPunchLonc();
            }
            items.add(address);
            result.add(items);
        }
        return xh;
    }
    
    private void throwExp(TokenUser user) {
        InformationCard informationCard = enterpriseService.getServiceInformation(
                user.getEntId(),
                ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
        );
        throw new BaseException("10070", "40005", "版本管控", informationCard);
    }
    
    @Override
    public JsonResult<List<DriverPunchStaVO>> punchSta(DriverPunchStaDTO reqDto, TokenUser user) {
        reqDto.setCarId(UserUtils.singleDevice(user)?user.getUserId():reqDto.getCarId());
        Integer mapType = Objects.nonNull(reqDto.getMapType()) ? reqDto.getMapType() : MapConstant.MAP_BAIDU;
        
        checkFunction(reqDto, user, reqDto.getCarId(), reqDto.getIsChild(), reqDto.getEntId());
        Integer total = baseMapper.getPunchStaCount(reqDto);
        if (total == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        
        List<DriverPunch> records = baseMapper.getPunchStaList(reqDto);
        return JsonResponseUtil.succ(handlePunchData(records, user, mapType), total, reqDto.getPageIndex(), reqDto.getPageSize());
    }

    @Override
    public List<DriverPunchStaVO> punchStaByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType, TokenUser user) {
        mapType = Objects.nonNull(mapType) ? mapType : MapConstant.MAP_BAIDU;
        LambdaQueryWrapper<DriverPunch> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DriverPunch::getCarId, carIdList);
        if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
            wrapper.and(w1 -> w1
                    .and(w2 -> w2.gt(DriverPunch::getPunchTime, startTime).lt(DriverPunch::getPunchTime, endTime))
                    .or(w3 -> w3.gt(DriverPunch::getWithdrawalTime, startTime).lt(DriverPunch::getWithdrawalTime, endTime)));
        }
        wrapper.orderByDesc(DriverPunch::getPunchTime);
        List<DriverPunch> driverPunches = baseMapper.selectList(wrapper);
        return handlePunchData(driverPunches, user, mapType);
    }

    /**
     * 打卡汇总查询条件
     * @param driverPunchStaDTO 司机打卡统计DTO
     * @return LambdaQueryWrapper<DriverPunch>
     */
    private LambdaQueryWrapper<DriverPunch> punchStaQueryCondition(TokenUser user, DriverPunchStaDTO driverPunchStaDTO) {
        // 版本校验
//        if (driverPunchStaDTO.getCarId() != null && !carFunctionService.checkCarVersion(driverPunchStaDTO.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD)) {
//            throwExp(user);
//        }
        Long entId = driverPunchStaDTO.getEntId() == null ? user.getUserType() : driverPunchStaDTO.getEntId();
        
        LambdaQueryWrapper<DriverPunch> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(driverPunchStaDTO.getCarId())) {
            wrapper.eq(DriverPunch::getCarId, driverPunchStaDTO.getCarId());
        } else {
            List<Long> entIds = new ArrayList<>();
            if(driverPunchStaDTO.getIsChild() == 1){
                entIds = enterpriseService.getEntIdListByUser(user, entId, true);
            }else{
                entIds.add(entId);
            }
            wrapper.in(DriverPunch::getEntId, entIds);
//            wrapper.in(DriverPunch::getCarId, getCarIdByFunction(user, entId));
        }
        if (Objects.nonNull(driverPunchStaDTO.getDriverName())) {
            wrapper.like(DriverPunch::getDriverName, driverPunchStaDTO.getDriverName());
        }
        if (Objects.nonNull(driverPunchStaDTO.getMachineName())) {
            wrapper.like(DriverPunch::getMachineName, driverPunchStaDTO.getMachineName());
        }
        if (Objects.nonNull(driverPunchStaDTO.getStartPunchTime()) && Objects.nonNull(driverPunchStaDTO.getEndPunchTime())) {
            wrapper.gt(DriverPunch::getPunchTime, driverPunchStaDTO.getStartPunchTime());
            wrapper.lt(DriverPunch::getPunchTime, driverPunchStaDTO.getEndPunchTime());
        }
        if (Objects.nonNull(driverPunchStaDTO.getStartWithdrawalTime()) && Objects.nonNull(driverPunchStaDTO.getEndWithdrawalTime())) {
            wrapper.gt(DriverPunch::getWithdrawalTime, driverPunchStaDTO.getStartWithdrawalTime());
            wrapper.lt(DriverPunch::getWithdrawalTime, driverPunchStaDTO.getEndWithdrawalTime());
        }
        wrapper.orderByDesc(DriverPunch::getPunchTime);
        return wrapper;
    }

    private List<DriverPunchStaVO> handlePunchData(List<DriverPunch> driverPunches, TokenUser user, Integer mapType) {
        List<DriverPunchStaVO> driverPunchStaVOS = new ArrayList<>();
        for (DriverPunch driverPunch : driverPunches) {
            DriverPunchStaVO driverPunchStaVO = BeanUtil.copyToEntity(driverPunch, DriverPunchStaVO.class);
            if (Objects.nonNull(driverPunch.getPunchLon()) && Objects.nonNull(driverPunch.getPunchLat())) {
                Point point = calibrateService.calibrateOffSet(driverPunch.getPunchLon(), driverPunch.getPunchLat(), mapType);
                driverPunchStaVO.setPunchLonc(point.getX());
                driverPunchStaVO.setPunchLatc(point.getY());
            }
            if (Objects.nonNull(driverPunch.getWithdrawalLon()) && Objects.nonNull(driverPunch.getWithdrawalLat())) {
                Point point = calibrateService.calibrateOffSet(driverPunch.getWithdrawalLon(), driverPunch.getWithdrawalLat(), mapType);
                driverPunchStaVO.setWithdrawalLonc(point.getX());
                driverPunchStaVO.setWithdrawalLatc(point.getY());
            }
            if (Objects.nonNull(driverPunch.getWithdrawalTime())) {
                driverPunchStaVO.setDuration(DateTimeUtil.getTimeDelta(driverPunch.getPunchTime(), driverPunch.getWithdrawalTime()));
                MileageData mileageData = positionService.mileageStaData(driverPunch.getCarId(),
                        DateTimeUtil.DateTimeToString(driverPunch.getPunchTime()),
                        DateTimeUtil.DateTimeToString(driverPunch.getWithdrawalTime()),
                        user);
                driverPunchStaVO.setMileage(Optional.ofNullable(mileageData.getTotalMileage()).orElse(0D));
            }
            driverPunchStaVOS.add(driverPunchStaVO);
        }
        return driverPunchStaVOS;
    }

    @Override
    public void punchStaExport(DriverPunchStaDTO reqDto, TokenUser user, HttpServletResponse response) {
        reqDto.setCarId(UserUtils.singleDevice(user)?user.getUserId():reqDto.getCarId());
        Integer mapType = Objects.nonNull(reqDto.getMapType()) ? reqDto.getMapType() : MapConstant.MAP_BAIDU;
        // 版本校验
        checkFunction(reqDto, user, reqDto.getCarId(), reqDto.getIsChild(), reqDto.getEntId());
        Integer total = baseMapper.getPunchStaCount(reqDto);
        List<DriverPunchStaVO> driverPunchStaVOS = new ArrayList<>();
        List<DriverPunch> driverPunchPage;
        for (int i = 0; i <= total / DRIVER_PUNCH_PAGE_SIZE; i++) {
            // 产品要求要导出所有数据，但限制每次最多10000条
            reqDto.setPageSize(BatchLimitConstant.MAX_COUNT_10000);
            driverPunchPage = baseMapper.getPunchStaList(reqDto);
            driverPunchStaVOS.addAll(handlePunchData(driverPunchPage, user, mapType));
        }
        // Excel表头
        String tableHeaders = excelHeaderBuilderService.getPunchStaTableHeaders(user.getLang());
        // 导出标题,国际化
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang();
        List<String> items;
        int xh = 1;

        Map<Integer, String> translate = languageTransService.translate(PunchExportTranslate.TRANS_TYPE.getType(), PunchExportTranslate.TRANS_CODE_LIST, lang);
        String unknownDriver = StringUtil.isNotBlank(translate.get(PunchExportTranslate.UNKNOWN_DRIVER.getTransCode()))
                ?  translate.get(PunchExportTranslate.UNKNOWN_DRIVER.getTransCode()) : "未知司机";
        String equipment = StringUtil.isNotBlank(translate.get(PunchExportTranslate.EQUIPMENT.getTransCode()))
                ?  translate.get(PunchExportTranslate.EQUIPMENT.getTransCode()) : "设备";
        String systemMatching = StringUtil.isNotBlank(translate.get(PunchExportTranslate.SYSTEM_MATCHING.getTransCode()))
                ?  translate.get(PunchExportTranslate.SYSTEM_MATCHING.getTransCode()) : "系统匹配";
        String normalPunch = StringUtil.isNotBlank(translate.get(PunchExportTranslate.NORMAL_PUNCH.getTransCode()))
                ?  translate.get(PunchExportTranslate.NORMAL_PUNCH.getTransCode()) : "正常打卡";
        String normalReturnPunch = StringUtil.isNotBlank(translate.get(PunchExportTranslate.NORMAL_RETURN_PUNCH.getTransCode()))
                ?  translate.get(PunchExportTranslate.NORMAL_RETURN_PUNCH.getTransCode()) : "正常退卡";

        String dayUnit = StringUtil.isNotBlank(translate.get(PunchExportTranslate.DAY.getTransCode()))
                ?  translate.get(PunchExportTranslate.DAY.getTransCode()) : "day";
        String hourUnit = StringUtil.isNotBlank(translate.get(PunchExportTranslate.TIME.getTransCode()))
                ?  translate.get(PunchExportTranslate.TIME.getTransCode()) : "hour";
        String minutesUnit = StringUtil.isNotBlank(translate.get(PunchExportTranslate.MINUTES.getTransCode()))
                ?  translate.get(PunchExportTranslate.MINUTES.getTransCode()) : "minutes";
        String secondsUnit = StringUtil.isNotBlank(translate.get(PunchExportTranslate.SECONDS.getTransCode()))
                ?  translate.get(PunchExportTranslate.SECONDS.getTransCode()) : "seconds";

        String mileageUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
        for (DriverPunchStaVO driverPunchStaVO : driverPunchStaVOS) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(Optional.ofNullable(driverPunchStaVO.getDriverName()).orElse(unknownDriver));
            items.add(Optional.ofNullable(driverPunchStaVO.getCardNumber()).orElse("-"));
            items.add(Optional.ofNullable(driverPunchStaVO.getMachineName()).orElse(""));
            items.add(driverPunchStaVO.getBelongName());
            items.add(Objects.equals(driverPunchStaVO.getPunchMethod(), 1) ? equipment : systemMatching);
            items.add(Objects.equals(driverPunchStaVO.getPunchStatus(), 1) ? normalPunch : systemMatching);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(driverPunchStaVO.getPunchTime()), user.getTimeZone(), user.getTimeScale()));
            String punchAddress = PlatformConstant.foreignURL + driverPunchStaVO.getPunchLatc() + "," + driverPunchStaVO.getPunchLonc();
            if (lang.contains("CN")) {
                punchAddress = PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchStaVO.getPunchLatc() + "&" + PlatformConstant.lngStr + driverPunchStaVO.getPunchLonc();
            }
            items.add(punchAddress);
            items.add(Objects.nonNull(driverPunchStaVO.getWithdrawalMethod()) ?
                    (Objects.equals(driverPunchStaVO.getWithdrawalMethod(), 1) ? equipment : systemMatching) : "");
            items.add(Objects.nonNull(driverPunchStaVO.getWithdrawalStatus()) ?
                    (Objects.equals(driverPunchStaVO.getWithdrawalStatus(), 1) ? normalReturnPunch : systemMatching) : "");
            String withdrawalTime = Objects.nonNull(driverPunchStaVO.getWithdrawalTime()) ? DateTimeUtil.DateTimeToString(driverPunchStaVO.getWithdrawalTime()) : "";
            items.add(StringUtil.isNotBlank(withdrawalTime) ? DateTimeUtil.convertUtc0ToLocalTime(withdrawalTime, user.getTimeZone(), user.getTimeScale()) : withdrawalTime);
            String withdrawalAddress = "";
            if (Objects.nonNull(driverPunchStaVO.getWithdrawalLonc()) && Objects.nonNull(driverPunchStaVO.getWithdrawalLatc())) {
                withdrawalAddress = PlatformConstant.foreignURL + driverPunchStaVO.getWithdrawalLatc() + "," + driverPunchStaVO.getWithdrawalLonc();
                if (lang.contains("CN")) {
                    withdrawalAddress = PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchStaVO.getWithdrawalLatc() + "&" + PlatformConstant.lngStr + driverPunchStaVO.getWithdrawalLonc();
                }
            }
            items.add(withdrawalAddress);
            if (null == driverPunchStaVO.getDuration()) {
                items.add("");
            } else {
                // 换算持续时长 2010 -> 33分30秒
                DurationFormatter.TimeUnitConfig timeUnitConfig = DurationFormatter.TimeUnitConfig.builder()
                        .dayUnit(dayUnit)
                        .hourUnit(hourUnit)
                        .minuteUnit(minutesUnit)
                        .secondUnit(secondsUnit)
                        .build();
                String duration = DurationFormatter.format(driverPunchStaVO.getDuration(),
                        TimeUnit.SECONDS,
                        timeUnitConfig,
                        false,
                        true);
//                String duration = DateUtil.formatBetween(driverPunchStaVO.getDuration() * 1000, BetweenFormatter.Level.SECOND);
                items.add(duration);
            }
            if (null == driverPunchStaVO.getMileage()){
                items.add("");
            }else {
                items.add(MileageUtil.getMileageByPerfence(driverPunchStaVO.getMileage().toString(), user.getMileageUnit()).getMileage2String() + mileageUnit);
            }
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    private void checkFunction(CommonBaseReq reqDto, TokenUser user, Long carId, Integer isChild, Long entId) {
        if(entId !=null){
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
            if (enterprise==null){
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
        if (Objects.nonNull(carId)) {
            if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD)) {
                throwExp(user);
            }
        }
        if (!carFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD, entId, isChild, null).getData()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD);
        reqDto.setVersionIds(versionIds);
        reqDto.setUtcNowTime(DateTimeUtil.getUTCNowTime());
        
        // 赋值父链路
        if (isChild != null && isChild == 1) {
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
            reqDto.setParentLink(enterprise.getParentLink());
        }
    }
    
    @Override
    public void processRfidPunch(PunchMsg punchMsg) {
        if (Objects.isNull(punchMsg)) {
            return;
        }

        if (punchMsg.getPunchType() != 1) {
            log.warn("暂不支持非打卡消息, {}", JSON.toJSONString(punchMsg));
            return;
        }

        DriverPunch driverPunch = transfer2DriverPunch(punchMsg);
        Integer duplicatePunch = driverPunchDao.findByCarIdAndPunchTime(driverPunch.getCarId(), DateTimeUtil.DateTimeToString(driverPunch.getPunchTime()));
        if (duplicatePunch > 0) {
            log.warn("重复打卡，{}", JSON.toJSONString(driverPunch));
            return;
        }

        log.info("司机打卡 {}", JSON.toJSONString(driverPunch));
        driverPunchDao.punch(driverPunch);

        //更新上一条打卡，进行上一条司机打卡退卡
        DriverPunch punchCar = getDriverPunch(punchMsg.getImei(), DateTimeUtil.DateTimeToString(driverPunch.getPunchTime()));
        processRfidWithdrawalByPunch(punchCar);
    }

    private DriverPunch transfer2DriverPunch(PunchMsg punchMsg) {
        DriverPunch driverPunch = new DriverPunch();
        BeanUtils.copyProperties(punchMsg, driverPunch);
        driverPunch.setId(IdUtil.getSnowflakeNextId());
        Date utc = DateTimeUtil.getUTCDate();
        driverPunch.setCreateTime(utc);
        driverPunch.setUpdateTime(utc);
        driverPunch.setPunchTime(DateTimeUtil.stringToDateTime(punchMsg.getPunchTime()));
        driverPunch.setPunchLon(punchMsg.getLon());
        driverPunch.setPunchLat(punchMsg.getLat());
        driverPunch.setPunchReusePos(punchMsg.getReusePos() ? YesOrNoConstant.YES : YesOrNoConstant.NO);

        setTerminalMsg(punchMsg.getImei(), driverPunch);
        trySetDriverMsg(driverPunch);
        tryPunchReusePosIfNecessary(punchMsg.getImei(), driverPunch);

        return driverPunch;
    }

    private void setTerminalMsg(String imei, DriverPunch driverPunch) {
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            throw new IllegalArgumentException("设备不存在, imei=" + imei);
        }
        Long carId = car.getCarId();
        driverPunch.setCarId(carId);
        driverPunch.setMachineName(car.getMachineName());
        driverPunch.setEntId(car.getEntId());
        
        ResDto resDto = enterpriseService.get(car.getEntId());
        if (Objects.nonNull(resDto)) {
            driverPunch.setBelongName(resDto.getEntName());
        }
    }

    private void trySetDriverMsg(DriverPunch driverPunch) {
        Driver driver = driverDao.getByCardNumber(driverPunch.getCardNumber());
        if (Objects.nonNull(driver)) {
            driverPunch.setDriverId(driver.getId());
            driverPunch.setDriverName(driver.getDriverName());
        }
    }

    private void tryPunchReusePosIfNecessary(String imei, DriverPunch driverPunch) {
        if (Objects.equals(driverPunch.getPunchReusePos(), YesOrNoConstant.NO)) {
            return;
        }
        Position lastPos = getLastPos(imei);
        if (Objects.nonNull(lastPos)) {
            driverPunch.setPunchLon(lastPos.getLon());
            driverPunch.setPunchLat(lastPos.getLat());
        }
    }

    private Position getLastPos(String imei) {
        String lastPosStr = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
        return JSON.parseObject(lastPosStr, Position.class);
    }


    @Override
    public void tryPunch(String imei, CarInfoChangeMsg.ChangeMsg changeMsg, LocalDateTime localDateTime) {
        String accChangeTimeNew = getAccChangeTimeNew(imei);

        String accChangeTimeOld = localDateTime.format(DatePattern.NORM_DATETIME_FORMATTER);
        if (!Objects.equals(accChangeTimeOld, accChangeTimeNew)) {
            LogUtil.info("{}延迟期间ACC已变更[{}->{}]，不触发退卡逻辑", imei, accChangeTimeOld, accChangeTimeNew);
            return;
        }

        DriverPunch punchMsg = getDriverPunch(imei, accChangeTimeOld);
        processRfidWithdrawal(punchMsg);
    }

    private void processRfidWithdrawal(DriverPunch driverPunch) {
        if (Objects.isNull(driverPunch)) {
            return;
        }

        LogUtil.info("司机退卡 {}", JSON.toJSONString(driverPunch));
        driverPunchDao.withdrawal(driverPunch);

    }

    /**
     * 打卡对上一条未退卡记录自动退卡
     *
     * @param driverPunch
     */
    private void processRfidWithdrawalByPunch(DriverPunch driverPunch) {
        if (Objects.isNull(driverPunch)) {
            return;
        }

        log.info("司机退卡，通过司机打卡逻辑进行退卡 {}", JSON.toJSONString(driverPunch));
        driverPunchDao.withdrawal(driverPunch);
    }

    private DriverPunch getDriverPunch(String imei, String accChangeTimeOld) {
        //查询打卡时间小于accChangeTimeOld
        Long lastDriverPunchId = getLastDriverPunchId(imei, accChangeTimeOld);
        if (Objects.isNull(lastDriverPunchId)) {
            log.warn("{}未打卡,不触发退卡记录,accChangeTimeOld[{}]", imei, accChangeTimeOld);
            return null;
        }
        DriverPunch driverPunch = new DriverPunch();
        driverPunch.setId(lastDriverPunchId);
        // 系统匹配
        driverPunch.setWithdrawalMethod(0);
        // 系统匹配
        driverPunch.setWithdrawalStatus(0);
        driverPunch.setWithdrawalTime(DateTimeUtil.stringToDateTime(accChangeTimeOld));
        driverPunch.setWithdrawalReusePos(YesOrNoConstant.YES);
        driverPunch.setUpdateTime(DateTimeUtil.getUTCDate());
        tryWithdrawalReusePosIfNecessary(imei, driverPunch);
        return driverPunch;
    }

    private void tryWithdrawalReusePosIfNecessary(String imei, DriverPunch driverPunch) {
        if (Objects.equals(driverPunch.getWithdrawalReusePos(), YesOrNoConstant.NO)) {
            return;
        }
        Position lastPos = getLastPos(imei);
        if (Objects.nonNull(lastPos)) {
            driverPunch.setWithdrawalLon(lastPos.getLon());
            driverPunch.setWithdrawalLat(lastPos.getLat());
        }
    }

    private Long getLastDriverPunchId(String imei, String accChangeTimeOld) {
        String carIdStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ID);
        if (StringUtil.isBlank(carIdStr)) {
            throw new IllegalArgumentException("设备不存在，imei=" + imei);
        }

        return driverPunchDao.getLastDriverPunchId(Long.parseLong(carIdStr), accChangeTimeOld);
    }

    private String getAccChangeTimeNew(String imei) {
        String acc = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.TIME_ACC_CHANGE);
        if (StringUtil.isBlank(acc)) {
            throw new IllegalStateException(imei + "查询不到ACC变更时间");
        }

        String[] split = acc.split(",");
        String accChangeTimeNew = split[0];
        if (StringUtil.isBlank(accChangeTimeNew)) {
            throw new IllegalStateException(imei + "查询不到ACC变更时间");
        }
        return accChangeTimeNew;
    }
    
    private List<Long> checkPunchFunction(Long carId, Long entId, Integer isChild, TokenUser user) {
        List<Long> carIds = new ArrayList<>();
        if (Objects.nonNull(carId)) {
            if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVER_PUNCH_RECORD)) {
                throwExp(user);
            }
        }
        return carIds;
    }
}
