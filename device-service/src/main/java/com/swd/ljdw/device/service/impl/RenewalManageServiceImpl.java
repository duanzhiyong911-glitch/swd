package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.ExpireTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.pojo.translate.DeviceRenewalTableHeader;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.constant.translate.VersionNameTranslate;
import com.swd.ljdw.device.entity.NoRenewalCarEntity;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.SearchDistributorDevicePageDto;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalQueryReqDto;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalSetReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.res.DeviceRenewalDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.NoRenewalCarDao;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.FunctionPackageService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.NoRenewalCarService;
import com.swd.ljdw.device.service.RenewalManageService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author lrk
 * @date 2025/10/24
 */
@Service
public class RenewalManageServiceImpl implements RenewalManageService {

    /**
     * 今日到期
     */
    private static final int EXPIRE_TODAY_TRANS_CODE = 101104;

    /**
     * {X}天后到期
     */
    private static final int ABOUT_TO_EXPIRE_TRANS_CODE = 101105;

    /**
     * 已到期{X}天
     */
    private static final int EXPIRED_TRANS_CODE = 101106;

    @Autowired
    private NoRenewalCarDao noRenewalCarDao;
    @Autowired
    private CarDao carDao;

    @Autowired
    private CarService carService;
    @Autowired
    private NoRenewalCarService noRenewalCarService;
    @Autowired
    private FunctionPackageService functionPackageService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private MachineTypeService machineTypeService;

    @Override
    public void setNoRenewalBatch(DeviceRenewalSetReqDto deviceRenewalSetReqDto) {
        if (BooleanUtils.isTrue(deviceRenewalSetReqDto.getNoRenewalFlag())) {
            innerDel(deviceRenewalSetReqDto.getCarIds());
        } else {
            List<CarDto> carDtos = carService.getByCarIds(deviceRenewalSetReqDto.getCarIds());
            List<NoRenewalCarEntity> noRenewalCarEntities = carDtos.stream()
                    .map(v -> NoRenewalCarEntity.builder().carId(v.getCarId()).entId(v.getEntId()).build())
                    .collect(Collectors.toList());
            noRenewalCarService.saveBatch(noRenewalCarEntities);
        }
    }

    @Override
    public void del(List<Long> carIds) {
        innerDel(carIds);
    }

    @Override
    public void updateEntId(Long entId, List<Long> carIds) {
        UpdateWrapper<NoRenewalCarEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("ent_id", entId).in("car_id", carIds);
        noRenewalCarService.update(updateWrapper);
    }

    @Override
    public PageVO<DeviceRenewalDto> pageList(TokenUser user, DeviceRenewalQueryReqDto deviceRenewalQueryReqDto) {
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(deviceRenewalQueryReqDto.getEntId());
        SearchDistributorDevicePageReqDto devicePageReqDto = transfer2SearchDistributorDevicePageReqDto(deviceRenewalQueryReqDto, enterpriseDto);
        String searchCondition = carService.getSearchCondition(devicePageReqDto, false);
        Integer total = carDao.searchDistributorDevicePageCountV3(searchCondition);
        List<SearchDistributorDevicePageDto> devicePageDtos = Lists.newArrayList();
        if (total > 0) {
            devicePageDtos = carDao.searchDistributorDevicePageV3(searchCondition, deviceRenewalQueryReqDto.getOffset(), deviceRenewalQueryReqDto.getPageSize());
        }

        PageVO<DeviceRenewalDto> pageVo = new PageVO<>();
        pageVo.setTotal(total);
        pageVo.setData(convert2DeviceRenewalDto(user, devicePageDtos));
        return pageVo;
    }

    @Override
    public void export(HttpServletResponse response, TokenUser user, DeviceRenewalQueryReqDto deviceRenewalQueryReqDto) {
        String tableHeader = getDeviceRenewalTableHeader(user, deviceRenewalQueryReqDto.getToRenewal());
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(deviceRenewalQueryReqDto.getEntId());
        SearchDistributorDevicePageReqDto devicePageReqDto = transfer2SearchDistributorDevicePageReqDto(deviceRenewalQueryReqDto, enterpriseDto);
        String searchCondition = carService.getSearchCondition(devicePageReqDto, false);
        Integer total = carDao.searchDistributorDevicePageCountV3(searchCondition);
        if (total <= 0 || total > 10000) {
            ExportExcelUtils.exportExcelByList(response, tableHeader, DateTimeUtil.getNowTimeyyyyMMdd(), Collections.emptyList());
        }

        List<SearchDistributorDevicePageDto> devicePageDtos = carDao.searchDistributorDevicePageV3(searchCondition, deviceRenewalQueryReqDto.getOffset(), deviceRenewalQueryReqDto.getPageSize());
        List<DeviceRenewalDto> deviceRenewalDtos = convert2DeviceRenewalDto(user, devicePageDtos);
        ExportExcelUtils.exportExcelByList(response, tableHeader, DateTimeUtil.getNowTimeyyyyMMdd(), convert2ExportValue(deviceRenewalDtos, user.getLang()));
    }

    private List<List<String>> convert2ExportValue(List<DeviceRenewalDto> deviceRenewalDtos, String lang) {
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER,
                Lists.newArrayList(EXPIRE_TODAY_TRANS_CODE, ABOUT_TO_EXPIRE_TRANS_CODE, EXPIRED_TRANS_CODE),
                lang);
        Map<Integer, String> expireTypeTranslateMap = languageTransService.translate(TranslationTypeEnum.EXPORT,
                Lists.newArrayList(DeviceRenewalTableHeader.PLATFORM_EXPIRATION_TIME.getTransCode(), DeviceRenewalTableHeader.USER_EXPIRATION_TIME.getTransCode()),
                lang);

        AtomicInteger no = new AtomicInteger(1);
        return deviceRenewalDtos.stream()
                .map(v -> {
                            List<String> value = new ArrayList<>();
                            value.add(String.valueOf(no.getAndIncrement()));
                            value.add(v.getMachineName());
                            value.add(v.getImei());
                            value.add(v.getCarNO());
                            value.add(v.getMachineTypeName());
                            value.add(v.getUserName());
                            value.add(v.getServiceVer());
                            if (Objects.equals(0, v.getExpireDay())) {
                                value.add(translateMap.get(EXPIRE_TODAY_TRANS_CODE));
                            } else if (v.getExpireDay() > 0) {
                                value.add(StringUtils.replaceIgnoreCase(translateMap.get(ABOUT_TO_EXPIRE_TRANS_CODE),
                                        MsgPushTransConstant.PLACEHOLDER, v.getExpireDay().toString()));
                            } else {
                                value.add(StringUtils.replaceIgnoreCase(translateMap.get(EXPIRED_TRANS_CODE),
                                        MsgPushTransConstant.PLACEHOLDER, v.getExpireDay().toString().substring(1)));
                            }
                            if (StringUtils.equals(v.getServiceTime(), v.getCustomExpireTime())) {
                                value.add(expireTypeTranslateMap.get(DeviceRenewalTableHeader.PLATFORM_EXPIRATION_TIME.getTransCode()).substring(0, 4));
                            } else {
                                value.add(expireTypeTranslateMap.get(DeviceRenewalTableHeader.USER_EXPIRATION_TIME.getTransCode()).substring(0, 4));
                            }
                            value.add(v.getServiceTime().substring(0, 10));
                            value.add(v.getCustomExpireTime().substring(0, 10));
                            return value;
                        }
                ).collect(toList());
    }

    private String getDeviceRenewalTableHeader(TokenUser user, Boolean toRenewal) {
        String time = DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.getUTCNowTime(), user.getTimeZone());
        StringBuilder tableHeaders = new StringBuilder();
        Map<Integer, String> translate = languageTransService.translate(DeviceRenewalTableHeader.TRANS_TYPE, DeviceRenewalTableHeader.TRANS_CODE_LIST, user.getLang());

        String topTitle = BooleanUtils.isTrue(toRenewal) ? translate.get(DeviceRenewalTableHeader.DEVICES_AWAITING_RENEWAL.getTransCode())
                : translate.get(DeviceRenewalTableHeader.NOT_RENEWED_UPON_EXPIRATION.getTransCode());
        tableHeaders.append(topTitle).append("|0,10;")
                .append(" ").append(translate.get(DeviceRenewalTableHeader.STATISTICS_DATE.getTransCode())).append("：").append(time).append("|0,10;")
                .append(" ").append(translate.get(DeviceRenewalTableHeader.TABULATION_TIME.getTransCode())).append("：").append(time).append("|0,10;")
                .append(translate.get(DeviceRenewalTableHeader.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DeviceRenewalTableHeader.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DeviceRenewalTableHeader.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(DeviceRenewalTableHeader.PLATE_NO.getTransCode())).append("|3,0#")
                .append(translate.get(DeviceRenewalTableHeader.MACHINE_TYPE.getTransCode())).append("|4,0#")
                .append(translate.get(DeviceRenewalTableHeader.ENT_NAME.getTransCode())).append("|5,0#")
                .append(translate.get(DeviceRenewalTableHeader.SERVICE_VER.getTransCode())).append("|6,0#")
                .append(translate.get(DeviceRenewalTableHeader.COUNTDOWN_TO_EXPIRATION.getTransCode())).append("|7,0#")
                .append(translate.get(DeviceRenewalTableHeader.EXPIRE_TYPE.getTransCode())).append("|8,0#")
                .append(translate.get(DeviceRenewalTableHeader.PLATFORM_EXPIRATION_TIME.getTransCode())).append("|9,0#")
                .append(translate.get(DeviceRenewalTableHeader.USER_EXPIRATION_TIME.getTransCode())).append("|10,0#");
        return tableHeaders.toString();
    }

    private List<DeviceRenewalDto> convert2DeviceRenewalDto(TokenUser user, List<SearchDistributorDevicePageDto> devicePageDtos) {
        Set<Long> versionIds = devicePageDtos.stream()
                .map(SearchDistributorDevicePageDto::getVersionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, RemoteSaasVersionVo> versionMap = CollectionUtils.isEmpty(versionIds) ? Collections.emptyMap() : functionPackageService.getVersionMap(versionIds);
        Map<Integer, String> versionNameTranslateMap = languageTransService.translate(TranslationTypeEnum.OTHER, VersionNameTranslate.TRANS_CODE_LIST, user.getLang());

        List<Long> entIdList = devicePageDtos.stream()
                .map(SearchDistributorDevicePageDto::getEntId)
                .distinct()
                .collect(toList());
        List<RemoteEnterpriseDto> enterpriseByEntIdList = enterpriseService.getEnterpriseByEntIdList(entIdList);
        Map<Long, String> entNameMap = enterpriseByEntIdList.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldVal, newVal) -> oldVal));

        Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();

        return devicePageDtos.stream()
                .map(v -> DeviceRenewalDto.builder()
                        .carId(v.getCarId().toString())
                        .customExpireTime(v.getCustomExpireTimeDisplay())
                        .serviceTime(v.getServiceTimeDisplay())
                        .imei(v.getImei())
                        .machineName(v.getMachineName())
                        .machineTypeName(machineTypeMap.get(v.getMachineType()).getMachineTypeName())
                        .carNO(v.getCarNo())
                        .expireType(StringUtils.equals(v.getCustomExpireTimeDisplay(), v.getServiceTimeDisplay())
                                ? ExpireTypeEnum.PLATFORM_EXPIRE.getType() : ExpireTypeEnum.USER_EXPIRE.getType())
                        .expireDay(Long.valueOf(DateTimeUtil.diffDays(v.getCustomExpireTimeDisplay(), DateTimeUtil.getUTCNowTime())).intValue())
                        .serviceVer(getServiceVer(versionMap.get(v.getVersionId()), versionNameTranslateMap))
                        .userName(entNameMap.get(v.getEntId()))
                        .build())
                .collect(Collectors.toList());
    }

    private String getServiceVer(RemoteSaasVersionVo remoteSaasVersionVo, Map<Integer, String> versionNameTranslateMap) {
        Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(remoteSaasVersionVo.getVersionName());
        return versionNameTranslateMap.getOrDefault(code, remoteSaasVersionVo.getVersionName());
    }

    private SearchDistributorDevicePageReqDto transfer2SearchDistributorDevicePageReqDto(DeviceRenewalQueryReqDto deviceRenewalQueryReqDto, EnterpriseDto enterpriseDto) {
        SearchDistributorDevicePageReqDto devicePageReqDto = new SearchDistributorDevicePageReqDto();
        devicePageReqDto.setSubFlag(BooleanUtils.isTrue(deviceRenewalQueryReqDto.getSubFlag()) ? 1 : 0);
        devicePageReqDto.setCarId(deviceRenewalQueryReqDto.getCarId());
        devicePageReqDto.setExpirType(Objects.nonNull(deviceRenewalQueryReqDto.getExpireType()) ? deviceRenewalQueryReqDto.getExpireType() : 1);
        devicePageReqDto.setExpirTimeType(Objects.nonNull(deviceRenewalQueryReqDto.getExpireTimeType()) ? deviceRenewalQueryReqDto.getExpireTimeType() : 5);
        if (Objects.isNull(deviceRenewalQueryReqDto.getOrderBy())) {
            // 默认按平台到期升序
            devicePageReqDto.setOrderBy(2);
            devicePageReqDto.setAsc(true);
        } else {
            devicePageReqDto.setOrderBy(deviceRenewalQueryReqDto.getOrderBy());
            devicePageReqDto.setAsc(deviceRenewalQueryReqDto.getAsc());
        }
        devicePageReqDto.setToRenewal(deviceRenewalQueryReqDto.getToRenewal());
        devicePageReqDto.setEntId(deviceRenewalQueryReqDto.getEntId());
        devicePageReqDto.setParentLink(enterpriseDto.getParentLink());
        devicePageReqDto.setPageIndex(deviceRenewalQueryReqDto.getPageIndex());
        devicePageReqDto.setPageSize(deviceRenewalQueryReqDto.getPageSize());
        return devicePageReqDto;
    }

    private void innerDel(List<Long> carIds) {
        QueryWrapper<NoRenewalCarEntity> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.in("car_id", carIds);
        noRenewalCarDao.delete(deleteWrapper);
    }
}
