package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.alarm.convertor.AisimApiConvertor;
import com.swd.ljdw.alarm.entity.dto.req.AisimApiFileResDto;
import com.swd.ljdw.alarm.entity.po.AisimApi;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.AisimApiMapper;
import com.swd.ljdw.alarm.service.AisimApiService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.LanguageTransService;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AisimApiServiceImpl implements AisimApiService {

    @Autowired
    private UserService userService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private AisimApiMapper aisimApiMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String addOrUpdate(MultipartFile file, String lang) throws IOException {
        List<AisimApiFileResDto> aisimApiList = EasyExcelUtils.readExcel(file, AisimApiFileResDto.class);

        int size = aisimApiList.size();
        int errorCount = 0;
        StringBuilder errorMsg = new StringBuilder();

        // 拿到api集合
        for( int i = 1; i <= size; i++ ) {
            AisimApiFileResDto item = aisimApiList.get(i-1);
            if (Objects.isNull(item) || Objects.isNull(item.getAppId()) || Objects.isNull(item.getApiKey())) {
                errorMsg.append(i+1).append(",");
                errorCount++;
                continue;
            }
            AisimApi aisimApi = AisimApiConvertor.INSTANCE.fromAisimApiFileResDto(item);
            RemoteEmployeeBriefInfoDto employee = userService.getEmployeeByUserName(item.getUserName());
            if(Objects.isNull(employee)){
                errorMsg.append(i+1).append(",");
                errorCount++;
                continue;
            }
            aisimApi.setEmployeeId(employee.getEmployeeId());
            aisimApi.setEntId(employee.getEntId());
            try{
                aisimApiMapper.replaceInto(aisimApi);
                // 更新客户在缓存中拥有的设备
                List<RemoteCarImeiDto> cars = deviceService.getDeviceByEnt(aisimApi.getEntId());
                if (CollUtil.isEmpty(cars)) {
                    continue;
                }
                Map<String/* sceneKey */, String/* imei */> sceneMap = cars.stream()
                        .map(RemoteCarImeiDto::getImei)
                        .collect(Collectors.toMap(RedisConstant::getAisimSceneKey, Function.identity()));
                redisService.addPipeline(sceneMap);
            }catch (BaseException e){
                errorCount++;
                errorMsg.append(i+1).append(",");
            }
        }
        // %s条数据导入成功，有%s条数据导入失败，第（%s）行失败
        String transMsg = languageTransService.translate(TranslationTypeEnum.ERROR, 70262, lang);
        return String.format(transMsg, (size - errorCount), errorCount, StringUtils.isEmpty(errorMsg) ? "" : errorMsg.substring(0, errorMsg.toString().length() - 1));
    }

    @Override
    public List<Long> getAisimApiEntIdList() {
        return aisimApiMapper.getAisimApiEntIdList();
    }

    @Override
    public List<AisimApi> getByEntId(Long entId) {
        return aisimApiMapper.getByEntId(entId);
    }
}

