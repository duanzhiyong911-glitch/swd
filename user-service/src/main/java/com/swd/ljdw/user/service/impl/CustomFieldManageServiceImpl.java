package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.CustomConfigurationFieldDictEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.AccStatusTableTras;
import com.swd.ljdw.commons.pojo.translate.DurationTranslation;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.dto.req.SaveUserCustomConfigReq;
import com.swd.ljdw.user.entity.dto.req.UserCustomFieldConfigUpdateReq;
import com.swd.ljdw.user.entity.dto.res.CustomFieldDictRes;
import com.swd.ljdw.user.entity.dto.res.UserCustomAndDefaultConfig;
import com.swd.ljdw.user.entity.dto.res.UserCustomFieldConfigAndDictRes;
import com.swd.ljdw.user.entity.dto.res.UserCustomFieldConfigRes;
import com.swd.ljdw.user.entity.pojo.CustomConfigField;
import com.swd.ljdw.user.entity.pojo.UserCustomFieldConfig;
import com.swd.ljdw.user.entity.dto.req.CustomFieldDictQueryReq;
import com.swd.ljdw.user.entity.dto.CustomFieldDictDto;
import com.swd.ljdw.user.mapper.core.CustomConfigFieldMapper;
import com.swd.ljdw.user.mapper.core.UserCustomFieldConfigMapper;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.service.CustomFieldManageService;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.MileageConvertService;
import com.swd.ljdw.user.util.BeanUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Service
public class CustomFieldManageServiceImpl implements CustomFieldManageService {

    private static final String ICON_PATH = "icon/app/";

    private static final String PC_ICON_PATH = "icon/pc/";

    @Autowired
    private UserCustomFieldConfigMapper userCustomFieldConfigMapper;

    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MileageConvertService mileageConvertService;

    @Resource
    private CustomConfigFieldMapper customConfigFieldMapper;

    @Override
    public void updateUserConfig(UserCustomFieldConfigUpdateReq updateReq, TokenUser tokenUser) {
        Integer fkIdType = FkIdType.fromUserType(tokenUser.getUserType());
        updateReq.setConfigType(CustomConfigurationFieldDictEnum.ConfigTypeEnum.APP.getType());
        userCustomFieldConfigMapper.saveOrUpdate(updateReq, tokenUser.getUserId(), fkIdType);
    }

    @Override
    public List<UserCustomFieldConfigAndDictRes> getUserConfigAndDict(CustomFieldDictQueryReq queryReq, TokenUser tokenUser, String lang) {
        if (Objects.nonNull(queryReq.getModuleType())) {
            UserCustomFieldConfigRes userConfig = getUserConfig(queryReq, tokenUser);
            List<CustomFieldDictRes> userDictList = innerGetDictRes(queryReq, lang, userConfig, tokenUser);
            return Collections.singletonList(new UserCustomFieldConfigAndDictRes(queryReq.getModuleType(), userDictList, userConfig));
        }

        return getAllType(tokenUser, lang);
    }

    /**
     * 获取用户自定义字段配置和默认配置
     * @param moduleType 模块类型
     * @param tokenUser 当前用户
     * @param lang 语言
     * @return 用户自定义字段配置和默认配置
     */
    @Override
    public UserCustomAndDefaultConfig getUserCustomAndDefaultConfig (Integer moduleType, TokenUser tokenUser, String lang) {
        if (Objects.isNull(moduleType)) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }
        //获取用户定义列表
        UserCustomFieldConfigRes userConfig = getUserCustomConfig(moduleType, tokenUser.getUserId(), tokenUser.getUserType());

        List<Integer> displayArray = getDisplayArray(moduleType);
        //获取传感器字段以及基础字段信息
        List<CustomConfigField> customConfigFields = customConfigFieldMapper.getDefaultFieldConfigByDisplay(displayArray);
        //字段信息转化以及翻译
        List<CustomFieldDictRes.CustomFieldDictInnerRes> defaultDictList = transferRes(customConfigFields, lang, tokenUser);

        //初始化默认打开字段
        initDefaultOpenField(userConfig, customConfigFields, moduleType);

        return new UserCustomAndDefaultConfig()
                .setModuleType(moduleType)
                .setUserConfig(userConfig)
                .setDefaultConfig(defaultDictList);
    }

    private void initDefaultOpenField (UserCustomFieldConfigRes userConfig, List<CustomConfigField> customConfigFields, Integer moduleType) {

        List<Integer> defaultOpenSensorList;

        if (CustomConfigurationFieldDictEnum.MODULE_LIST.equals(moduleType)) {
            // 监控列表默认打开的传感器字段：定位时间、定位方式、ACC、油电状态
            defaultOpenSensorList = Arrays.asList(CustomConfigurationFieldDictEnum.POINT_TIME.getId(), CustomConfigurationFieldDictEnum.POINT_TYPE.getId(), CustomConfigurationFieldDictEnum.ACC.getId(), CustomConfigurationFieldDictEnum.OIL_ELECTRICITY_STATUS.getId());
        } else if (CustomConfigurationFieldDictEnum.MODULE_MAP.equals(moduleType)) {
            // 监控地图默认打开所有传感器字段
            defaultOpenSensorList = customConfigFields.stream().filter(field -> CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType().equals(field.getDisplayLocation()))
                    .sorted(Comparator.comparing(CustomConfigField::getFieldId))
                    .map(CustomConfigField::getFieldId)
                    .collect(Collectors.toList());
        } else if (CustomConfigurationFieldDictEnum.MODULE_TOOL_FLOAT.equals(moduleType)){
            // 底部工具浮窗默认都打开
            defaultOpenSensorList = customConfigFields
                    .stream().filter(field -> CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.TOOL_FLOAT.getType().equals(field.getDisplayLocation()))
                    .sorted(Comparator.comparing(CustomConfigField::getFieldId))
                    .map(CustomConfigField::getFieldId)
                    .collect(Collectors.toList());
        } else {
            // 不支持的模块类型，直接返回
            return;
        }
        // 合并默认字段和已有字段
        String mergedOpenSensor = mergeOpenSensor(userConfig.getSensor(),userConfig.getOpenSensor(), defaultOpenSensorList);
        userConfig.setOpenSensor(mergedOpenSensor);
    }

    /**
     * 合并已有开放传感器字段和默认开放字段
     * @param defaultOpenSensorList 默认开放传感器ID列表
     * @return 合并后的开放传感器字段，逗号分隔
     */
    private String mergeOpenSensor (String sensor, String openSensor, List<Integer> defaultOpenSensorList) {

        Set<Integer> openSensorSet = new HashSet<>();

        // 添加已有字段
        if (StringUtils.isNotBlank(sensor) && StringUtils.isNotBlank(openSensor)) {
            openSensorSet.addAll(Arrays.stream(openSensor.split(";"))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(Integer::valueOf)
                    .collect(Collectors.toList()));
        } else if (StringUtils.isAllBlank(sensor, openSensor)) {
            // 用户默认没配置时，添加默认字段
            openSensorSet.addAll(defaultOpenSensorList);
        }
        // 转换为逗号分隔的字符串
        return openSensorSet.stream().sorted(Comparator.comparingInt(Integer::intValue)).map(String::valueOf).collect(Collectors.joining(";"));
    }

    private static List<Integer> getDisplayArray (Integer moduleType) {
        List<Integer> displayArray = new ArrayList<>();
        //监控列表自定义分为传感器字段以及基础字段
        if (CustomConfigurationFieldDictEnum.MODULE_LIST.equals(moduleType)) {
            displayArray.add(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType());
            displayArray.add(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.BASE.getType());
        }
        //监控地图查询传感器字段
        if (CustomConfigurationFieldDictEnum.MODULE_MAP.equals(moduleType)) {
            displayArray.add(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType());
        }
        //查询工具浮窗字段
        if (CustomConfigurationFieldDictEnum.MODULE_TOOL_FLOAT.equals(moduleType)) {
            displayArray.add(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.TOOL_FLOAT.getType());
        }
        return displayArray;
    }

    /**
     * 保存或更新用户自定义列表配置
     * @param updateReq 保存或更新用户自定义列表配置请求参数
     * @param tokenUser 当前用户
     */
    @Override
    public void saveOrUpdateUserCustomConfig (SaveUserCustomConfigReq updateReq, TokenUser tokenUser) {

        if(Objects.isNull(updateReq)){
            return;
        }

        if (CustomConfigurationFieldDictEnum.MODULE_LIST.equals(updateReq.getModuleType())) {
            long openCount = StrUtil.split(updateReq.getOpenSensor(), ";").size();
            //限制开启配置字段列表最多只能选择6个
            if (openCount > 6) {
                throw new BaseException(DetailedErrorType.MOST_SELECT_SIX_SENSOR_INFORMATION, 30303);
            }
        }

        UserCustomFieldConfig userConfig = getUserCustomFieldConfig(updateReq.getModuleType(), tokenUser.getUserId(), tokenUser.getUserType());
        if(Objects.isNull(userConfig)){
            userConfig = new UserCustomFieldConfig();
            userConfig.setFkId(tokenUser.getUserId());
            userConfig.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
            userConfig.setModuleType(updateReq.getModuleType());
            userConfig.setSensor(updateReq.getSensor());
            userConfig.setOpenSensor(updateReq.getOpenSensor());
            userConfig.setConfigType(CustomConfigurationFieldDictEnum.ConfigTypeEnum.PC.getType());
            userCustomFieldConfigMapper.insert(userConfig);
            return;
        }
        userConfig.setSensor(updateReq.getSensor());
        userConfig.setOpenSensor(updateReq.getOpenSensor());
        userConfig.setUpdateTime(new Date());
        userCustomFieldConfigMapper.updateById(userConfig);
    }

    /**
     * 翻译并转换为自定义列表
     * @param customConfigFields 默认自定义字段列表
     * @param lang 语言
     * @return
     */
    private List<CustomFieldDictRes.CustomFieldDictInnerRes> transferRes (List<CustomConfigField> customConfigFields, String lang, TokenUser tokenUser) {
        // 公里英里
        String mileagePerfence = mileageConvertService.getMileagePerfence(tokenUser.getUserId(), FkIdType.fromUserType(tokenUser.getUserType()));
        String pointTime = DateTimeUtil.convertLocalTimeTo12Scale(CustomConfigurationFieldDictEnum.POINT_TIME.getValueExample(), tokenUser.getTimeScale());
        List<Integer> transCodes = customConfigFields
                .stream()
                .flatMap(configField -> Stream.of(configField.getFieldNameTransCode(), configField.getFieldDescTransCode(), configField.getValueExampleTransCode()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER, transCodes, lang);


        return customConfigFields.stream().map(field -> {
            CustomFieldDictRes.CustomFieldDictInnerRes res = new CustomFieldDictRes.CustomFieldDictInnerRes();
            res.setId(field.getFieldId());
            res.setFieldName(translateMap.getOrDefault(field.getFieldNameTransCode(), field.getFieldName()));
            res.setFieldDesc(translateMap.getOrDefault(field.getFieldDescTransCode(), field.getFieldDesc()));
            res.setValueExample(translateMap.getOrDefault(field.getValueExampleTransCode(), field.getValueExample()));

            if (Objects.equals(field.getFieldId(), CustomConfigurationFieldDictEnum.TODAY_MILEAGE.getId()) || Objects.equals(field.getFieldId(), CustomConfigurationFieldDictEnum.TOTAL_MILEAGE.getId())) {
                res.setValueExample(field.getValueExample() + mileagePerfence);
            }

            if (Objects.equals(field.getFieldId(), CustomConfigurationFieldDictEnum.POINT_TIME.getId()) || Objects.equals(field.getFieldId(), CustomConfigurationFieldDictEnum.HEART_TIME.getId())) {
                res.setValueExample(pointTime);
            }

            if (StringUtils.isNotBlank(field.getPcIconUrl())) {
                res.setIconUrl(AliOSSUtil.getUrl(PC_ICON_PATH + field.getPcIconUrl()));
            }
            return res;
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * 获取用户自定义字段列表配置
     * @param moduleType 模块类型
     * @return 用户自定义字段列表配置
     */
    private UserCustomFieldConfigRes getUserCustomConfig (Integer moduleType, Long userId, Integer userType) {
        UserCustomFieldConfig userCustomFieldConfig = getUserCustomFieldConfig(moduleType, userId, userType);

        if (Objects.nonNull(userCustomFieldConfig)) {
            return BeanUtil.copyToEntity(userCustomFieldConfig, UserCustomFieldConfigRes.class);
        }

        return new UserCustomFieldConfigRes();
    }

    private UserCustomFieldConfig getUserCustomFieldConfig (Integer moduleType, Long userId, Integer userType) {
        return new LambdaQueryChainWrapper<>(userCustomFieldConfigMapper)
                .eq(UserCustomFieldConfig::getFkId, userId)
                .eq(UserCustomFieldConfig::getFkIdType, FkIdType.fromUserType(userType))
                .eq(UserCustomFieldConfig::getModuleType, moduleType)
                .eq(UserCustomFieldConfig::getConfigType, CustomConfigurationFieldDictEnum.ConfigTypeEnum.PC.getType())
                .last(" limit 1")
                .one();
    }

    private List<UserCustomFieldConfigAndDictRes> getAllType(TokenUser tokenUser, String lang) {
        UserCustomFieldConfigRes userListConfig = getUserConfig(new CustomFieldDictQueryReq(CustomConfigurationFieldDictEnum.MODULE_LIST), tokenUser);
        List<CustomFieldDictDto> defaultDict = getDefaultDict(null, lang, tokenUser);
        List<CustomFieldDictRes> userListDictList = transferToCustomFieldDictRes(buildDict(defaultDict, userListConfig), CustomConfigurationFieldDictEnum.MODULE_LIST);

        UserCustomFieldConfigRes userMapConfig = getUserConfig(new CustomFieldDictQueryReq(CustomConfigurationFieldDictEnum.MODULE_MAP), tokenUser);
        defaultDict.removeIf(v -> !v.getDisplayLocation().contains(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType()));
        List<CustomFieldDictRes> userMapDictList = transferToCustomFieldDictRes(buildDict(defaultDict, userMapConfig), CustomConfigurationFieldDictEnum.MODULE_MAP);

        return Lists.newArrayList(new UserCustomFieldConfigAndDictRes(CustomConfigurationFieldDictEnum.MODULE_LIST, userListDictList, userListConfig),
                new UserCustomFieldConfigAndDictRes(CustomConfigurationFieldDictEnum.MODULE_MAP, userMapDictList, userMapConfig));
    }

    private UserCustomFieldConfigRes getUserConfig(CustomFieldDictQueryReq queryReq, TokenUser user) {
        if (Objects.isNull(queryReq.getModuleType())) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }
        QueryWrapper<UserCustomFieldConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("module_type", queryReq.getModuleType());
        wrapper.eq("fk_id", user.getUserId());
        wrapper.eq("fk_id_type", FkIdType.fromUserType(user.getUserType()));
        wrapper.eq("config_type", CustomConfigurationFieldDictEnum.ConfigTypeEnum.APP.getType());
        UserCustomFieldConfig userCustomFieldConfig = userCustomFieldConfigMapper.selectOne(wrapper);
        if (Objects.isNull(userCustomFieldConfig)) {
            return getDefaultConfig(queryReq.getModuleType());
        }

        // 补充默认值和新传感器
        fillDefaultValueAndNewSensor(userCustomFieldConfig, getDefaultConfig(queryReq.getModuleType()));
        return BeanUtil.copyToEntity(userCustomFieldConfig, UserCustomFieldConfigRes.class);
    }

    private List<CustomFieldDictRes> innerGetDictRes(CustomFieldDictQueryReq queryReq, String lang, UserCustomFieldConfigRes userConfig, TokenUser tokenUser) {
        List<CustomFieldDictDto> customFieldDictDtos = buildDict(getDefaultDict(queryReq.getModuleType(), lang, tokenUser), userConfig);
        return transferToCustomFieldDictRes(customFieldDictDtos, queryReq.getModuleType());
    }

    private void fillDefaultValueAndNewSensor(UserCustomFieldConfig userConfig, UserCustomFieldConfigRes defaultConfig) {
        if (Objects.isNull(userConfig.getTitle())) {
            userConfig.setTitle(defaultConfig.getTitle());
        }
        if (Objects.isNull(userConfig.getSubTitle())) {
            userConfig.setSubTitle(defaultConfig.getSubTitle());
        }
        if (Objects.isNull(userConfig.getBottomContent())) {
            userConfig.setBottomContent(defaultConfig.getBottomContent());
        }
        if (StringUtils.isBlank(userConfig.getSensor())) {
            userConfig.setSensor(defaultConfig.getSensor());
        } else {
            List<Integer> allSensor = CustomConfigurationFieldDictEnum.getAllSensor();
            List<String> userConfigSensorList = Splitter.on(";").omitEmptyStrings().splitToList(userConfig.getSensor());
            String lackSensor = allSensor.stream()
                    .map(Object::toString)
                    .filter(v -> !userConfigSensorList.contains(v))
                    .collect(Collectors.joining(";"));
            userConfig.setSensor(userConfig.getSensor() + ";" + lackSensor);
        }
        if (Objects.isNull(userConfig.getOpenSensor())) {
            userConfig.setOpenSensor(defaultConfig.getOpenSensor());
        }
    }

    private UserCustomFieldConfigRes getDefaultConfig(Integer moduleType) {
        UserCustomFieldConfigRes userCustomFieldConfig = new UserCustomFieldConfigRes();
        userCustomFieldConfig.setModuleType(moduleType);
        if (CustomConfigurationFieldDictEnum.isModuleList(moduleType)) {
            // 默认项
            userCustomFieldConfig.setTitle(CustomConfigurationFieldDictEnum.DEVICE_NAME.getId());
            userCustomFieldConfig.setSubTitle(CustomConfigurationFieldDictEnum.IMEI.getId());
            userCustomFieldConfig.setBottomContent(CustomConfigurationFieldDictEnum.NOTHING.getId());
        }
        userCustomFieldConfig.setSensor(CustomConfigurationFieldDictEnum.getAllSensor().stream().map(Object::toString).collect(Collectors.joining(";")));
        userCustomFieldConfig.setOpenSensor(CustomConfigurationFieldDictEnum.getOpenSensor(moduleType).stream().map(Object::toString).collect(Collectors.joining(";")));
        return userCustomFieldConfig;
    }

    private List<CustomFieldDictDto> buildDict(List<CustomFieldDictDto> defaultCustomFieldDictRes, UserCustomFieldConfigRes userConfig) {
        Map<Integer, CustomFieldDictDto> dictMap = defaultCustomFieldDictRes.stream()
                .collect(Collectors.toMap(CustomFieldDictDto::getId, Function.identity()));
        // 非传感器
        List<CustomFieldDictDto> notSensor = defaultCustomFieldDictRes.stream()
                .filter(v -> !v.getDisplayLocation().contains(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType()))
                .collect(Collectors.toList());
        // 传感器
        List<CustomFieldDictDto> sensorList = Splitter.on(";").omitEmptyStrings().splitToList(userConfig.getSensor()).stream()
                .map(v -> {
                    return dictMap.get(Integer.parseInt(v));
                })
                .collect(Collectors.toList());
        List<CustomFieldDictDto> result = Lists.newArrayList();
        result.addAll(notSensor);
        result.addAll(sensorList);
        return result;
    }

    private List<CustomFieldDictDto> getDefaultDict(Integer moduleType, String lang, TokenUser tokenUser) {
        // 公里英里
        String mileagePerfence = mileageConvertService.getMileagePerfence(tokenUser.getUserId(), FkIdType.fromUserType(tokenUser.getUserType()));
        String pointTime = DateTimeUtil.convertLocalTimeTo12Scale(CustomConfigurationFieldDictEnum.POINT_TIME.getValueExample(), tokenUser.getTimeScale());

        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER, getAllTransCodes(), lang);
        List<CustomFieldDictDto> result = Arrays.stream(CustomConfigurationFieldDictEnum.values())
                .map(v -> {
                    CustomFieldDictDto customFieldDictDto = new CustomFieldDictDto();
                    customFieldDictDto.setId(v.getId());
                    customFieldDictDto.setIconUrl(v.getIconUrl());
                    customFieldDictDto.setDisplayLocation(v.getDisplayLocationTypes().stream()
                            .map(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum::getType).collect(Collectors.toList()));
                    if (Objects.isNull(v.getFieldNameTransCode())) {
                        customFieldDictDto.setFieldName(v.getFieldName());
                    } else {
                        customFieldDictDto.setFieldName(translateMap.get(v.getFieldNameTransCode()));
                    }
                    if (Objects.isNull(v.getFieldDescTransCode())) {
                        customFieldDictDto.setFieldDesc(v.getFieldDesc());
                    } else {
                        customFieldDictDto.setFieldDesc(translateMap.get(v.getFieldDescTransCode()));
                    }
                    if (Objects.isNull(v.getValueExampleTransCode())) {
                        customFieldDictDto.setValueExample(v.getValueExample());
                    } else {
                        customFieldDictDto.setValueExample(translateMap.get(v.getValueExampleTransCode()));
                    }
                    // ACC特殊处理，因为【1时23分】无法直接翻译成【1H23M】
                    if (Objects.equals(v.getId(), CustomConfigurationFieldDictEnum.ACC.getId())) {
                        customFieldDictDto.setValueExample(
                                translateMap.get(AccStatusTableTras.ON.getTransCode()) + "（1"
                                + translateMap.get(DurationTranslation.HOUR.getTransCode())
                                + "23" + translateMap.get(DurationTranslation.MINUTE.getTransCode()) + "）"
                        );
                    }
                    if (Objects.equals(v.getId(), CustomConfigurationFieldDictEnum.TODAY_MILEAGE.getId())
                            || Objects.equals(v.getId(), CustomConfigurationFieldDictEnum.TOTAL_MILEAGE.getId())) {
                        customFieldDictDto.setValueExample(v.getValueExample() + mileagePerfence);
                    }
                    if (Objects.equals(v.getId(), CustomConfigurationFieldDictEnum.POINT_TIME.getId())
                            || Objects.equals(v.getId(), CustomConfigurationFieldDictEnum.HEART_TIME.getId())) {
                        customFieldDictDto.setValueExample(pointTime);
                    }
                    return customFieldDictDto;
                }).collect(Collectors.toList());

        // 【监控地图】只有传感器
        if (Objects.nonNull(moduleType) && !CustomConfigurationFieldDictEnum.isModuleList(moduleType)) {
            result.removeIf(v -> !v.getDisplayLocation().contains(CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR.getType()));
        }

        return result;
    }

    private List<Integer> getAllTransCodes() {
        List<Integer> allTransCodes = CustomConfigurationFieldDictEnum.getAllTransCodes();
        allTransCodes.add(AccStatusTableTras.ON.getTransCode());
        allTransCodes.add(DurationTranslation.HOUR.getTransCode());
        allTransCodes.add(DurationTranslation.MINUTE.getTransCode());
        return allTransCodes;
    }

    private List<CustomFieldDictRes> transferToCustomFieldDictRes(List<CustomFieldDictDto> customFieldDictDtos, Integer moduleType) {
        List<CustomFieldDictRes> result = Lists.newArrayList();
        result.add(buildCustomFieldDictRes(moduleType, customFieldDictDtos, CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.TITLE));
        result.add(buildCustomFieldDictRes(moduleType, customFieldDictDtos, CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SUB_TITLE));
        result.add(buildCustomFieldDictRes(moduleType, customFieldDictDtos, CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.SENSOR));
        result.add(buildCustomFieldDictRes(moduleType, customFieldDictDtos, CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum.BOTTOM_CONTENT));
        return result.stream().filter(v -> CollectionUtils.isNotEmpty(v.getDictList())).collect(Collectors.toList());
    }

    private CustomFieldDictRes buildCustomFieldDictRes(Integer moduleType, List<CustomFieldDictDto> customFieldDictDtos,
                                                       CustomConfigurationFieldDictEnum.DisplayLocationTypeEnum type) {
        List<CustomFieldDictRes.CustomFieldDictInnerRes> dictList = customFieldDictDtos.stream()
                .filter(v -> v.getDisplayLocation().contains(type.getType()))
                .map(v -> {
                    CustomFieldDictRes.CustomFieldDictInnerRes customFieldDictInnerRes = new CustomFieldDictRes.CustomFieldDictInnerRes();
                    BeanUtils.copyProperties(v, customFieldDictInnerRes);
                    if (StringUtils.isNotBlank(customFieldDictInnerRes.getIconUrl())) {
                        customFieldDictInnerRes.setIconUrl(concatUrl(customFieldDictInnerRes.getIconUrl()));
                    }
                    return customFieldDictInnerRes;
                }).collect(Collectors.toList());
        CustomFieldDictRes customFieldDictRes = new CustomFieldDictRes();
        customFieldDictRes.setDisplayLocation(type.getType());
        customFieldDictRes.setModuleType(moduleType);
        customFieldDictRes.setDictList(dictList);
        return customFieldDictRes;
    }

    private String concatUrl(String iconUrl) {
        return AliOSSUtil.getUrl(ICON_PATH + iconUrl);
    }

}
