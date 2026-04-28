package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.enums.ExpireTypeEnum;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.constant.translate.ExpireMsgTableHeaders;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.ExpireMsgReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireMsgResDto;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.ExpireMsgDao;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExpireMsgService;
import com.swd.ljdw.device.service.LanguageService;
import io.seata.common.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("expireMsgService")
public class ExpireMsgServiceImpl implements ExpireMsgService {

    @Autowired
    private ExpireMsgDao expireMsgDao;

    @Autowired
    private CarService carService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private LanguageService languageService;

    @Override
    public IPage<ExpireMsgResDto> getList(ExpireMsgReqDto req) {
        IPage<ExpireMsgResDto> list = expireMsgDao.getList(Page.of(req.getPageIndex(), req.getPageSize()), req);
        if (CollectionUtils.isEmpty(list.getRecords())) {
            return list;
        }
        fillInfo(list.getRecords());
        return list;
    }

    @Override
    public void insertBatch(List<ExpireMsgResDto> expireMsgResDtos) {
        if (CollectionUtils.isEmpty(expireMsgResDtos)) {
            return;
        }
        expireMsgDao.insertBatch(expireMsgResDtos);
    }

    @Override
    public byte[] getExpireMsgListOutputStream(String lang, String detailId) {
        List<ExpireMsgResDto> list = expireMsgDao.getByDetailId(detailId);
        fillInfo(list);
        ByteArrayOutputStream bos = ExportExcelUtils.getExcelOutStreamByList(getExpireMsgListTableHeaders(lang), convert2Values(lang, list));
        return bos.toByteArray();
    }

    private List<List<String>> convert2Values(String lang, List<ExpireMsgResDto> list) {
        List<LanguageTransVo> languageTransVos = languageService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
                .lang(lang)
                .codes(Lists.newArrayList(TabelHeadersTranscodeConstant.EXPIRE_TIME, 4750,
                        TabelHeadersTranscodeConstant.EXPIRED, TabelHeadersTranscodeConstant.ABOUT_TO_EXPIRE))
                .build());
        Map<Integer, String> transMap = languageTransVos.stream().collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans));

        List<List<String>> rows = Lists.newArrayList();
        int no = 1;
        for (ExpireMsgResDto expireMsgResDto : list) {
            Integer expireTypeTransCode = Objects.equals(ExpireTypeEnum.PLATFORM_EXPIRE.getType(), expireMsgResDto.getExpireType())
                    ? TabelHeadersTranscodeConstant.EXPIRE_TIME : 4750;
            String status = expireMsgResDto.getExpireDay() >= 0 ? transMap.get(TabelHeadersTranscodeConstant.ABOUT_TO_EXPIRE)
                    : transMap.get(TabelHeadersTranscodeConstant.EXPIRED);
            List<String> row = Lists.newArrayList();
            row.add(Integer.toString(no));
            row.add(expireMsgResDto.getMachineName());
            row.add(expireMsgResDto.getImei());
            row.add(expireMsgResDto.getUserName());
            row.add(transMap.get(expireTypeTransCode));
            row.add(expireMsgResDto.getCustomExpireTime().substring(0, 10));
            row.add(expireMsgResDto.getServiceTime().substring(0, 10));
            row.add(status);
            rows.add(row);
            no++;
        }
        return rows;
    }

    public String getExpireMsgListTableHeaders(String lang) {
        List<LanguageTransVo> languageTransVos = languageService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
                .lang(lang)
                .codes(ExpireMsgTableHeaders.TRANS_CODE_LIST)
                .build());
        Map<Integer, String> transMap = languageTransVos.stream().collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans));
        return String.join("#",
                Lists.newArrayList(
                        transMap.get(ExpireMsgTableHeaders.NUMBER.getTransCode()),
                        transMap.get(ExpireMsgTableHeaders.DEVICE_NAME.getTransCode()),
                        "IMEI",
                        transMap.get(ExpireMsgTableHeaders.ENT_NAME.getTransCode()),
                        transMap.get(ExpireMsgTableHeaders.EXPIRE_TYPE.getTransCode()),
                        transMap.get(ExpireMsgTableHeaders.USER_EXPIRATION_TIME.getTransCode()),
                        transMap.get(ExpireMsgTableHeaders.PLATFORM_EXPIRATION_TIME.getTransCode()),
                        transMap.get(ExpireMsgTableHeaders.STATUS.getTransCode())
                ));
    }

    private void fillInfo(List<ExpireMsgResDto> expireMsgResDtos) {
        expireMsgResDtos.forEach(v -> {
            if (StringUtils.equals(v.getCustomExpireTime(), v.getServiceTime())) {
                v.setExpireType(ExpireTypeEnum.PLATFORM_EXPIRE.getType());
            } else {
                v.setExpireType(ExpireTypeEnum.USER_EXPIRE.getType());
            }
        });

        List<Long> carIds = expireMsgResDtos.stream().map(ExpireMsgResDto::getCarId).collect(Collectors.toList());
        List<CarDto> carDtos = carService.getByCarIds(carIds);
        if (CollectionUtils.isEmpty(carDtos)) {
            return;
        }

        Map<Long, CarDto> carId2CarDto = carDtos.stream().collect(Collectors.toMap(CarDto::getCarId, Function.identity()));
        List<RemoteEnterpriseDto> enterpriseDtos = enterpriseService.getEnterpriseByEntIdList(
                carId2CarDto.values().stream().map(CarDto::getEntId).distinct().collect(Collectors.toList()));
        Map<Long, String> entId2EntName = enterpriseDtos.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (a, b) -> a));
        expireMsgResDtos.forEach(v -> {
            v.setUserName(entId2EntName.get(carId2CarDto.get(v.getCarId()).getEntId()));
            v.setCarNO(carId2CarDto.get(v.getCarId()).getCarNO());
        });
    }

}