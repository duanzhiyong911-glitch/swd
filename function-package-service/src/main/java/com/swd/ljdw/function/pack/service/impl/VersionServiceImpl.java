package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.FunctionBuzTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.constant.FunctionBuzTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.constant.OnSaleConstant;
import com.swd.ljdw.function.pack.constant.VersionFunctionConstant;
import com.swd.ljdw.function.pack.constant.translate.VersionNameTranslate;
import com.swd.ljdw.function.pack.entity.dto.feign.SaasCarVersion;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.dto.version.*;
import com.swd.ljdw.function.pack.entity.po.*;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.vo.version.*;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigDetailVO;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigQueryListVO;
import com.swd.ljdw.function.pack.mapper.core.VersionMapper;
import com.swd.ljdw.function.pack.schedule.FunctionCacheJob;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.DeviceService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.feign.SaasCarVersionService;
import com.swd.ljdw.function.pack.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements VersionService {

    @Autowired
    private VersionMapper versionMapper;
    @Autowired
    private VersionPeriodService versionPeriodService;
    @Autowired
    private VersionFunctionService versionFunctionService;
    @Autowired
    private VersionAgentConfigService versionAgentConfigService;
    @Autowired
    private VersionAgentConfigDetailService versionAgentConfigDetailService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private FunctionService functionService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private CarService carService;
    @Autowired
    private VersionMachinetypeService versionMachinetypeService;
    @Autowired
    @Qualifier("functionPackageThreadPool")
    private ThreadPoolTaskExecutor functionPackageThreadPoolExecutor;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(VersionSaveDTO versionSaveDTO) {
        List<Long> funcIdList = versionSaveDTO.getFuncIdList();
        setDefaultFunction(funcIdList);
        // 1.新增版本
        Version version = BeanUtil.copyToEntity(versionSaveDTO, Version.class);
        version.init();
        versionMapper.insert(version);
        Long versionId = version.getVersionId();

        // 2.新增版本代理配置
        VersionAgentConfig agentConfig = new VersionAgentConfig();
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(versionSaveDTO.getEntId());
        if (Objects.isNull(enterpriseDTO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        agentConfig.setEntId(versionSaveDTO.getEntId());
        agentConfig.setEntType(enterpriseDTO.getEntType());
        agentConfig.setEntName(enterpriseDTO.getEntName());
        agentConfig.setEntLevel(enterpriseDTO.getEntLevel());
        agentConfig.setEntParentId(-1L);
        agentConfig.setVersionId(versionId);
        versionAgentConfigService.save(agentConfig);

        List<VersionPeriod> periods = BeanUtil.copyToList(versionSaveDTO.getPeriodSaveDTOs(), VersionPeriod.class);
        periods.forEach(period -> {
            // 3.新增版本周期
            BigDecimal primePrice = period.getPrimePrice();
            BigDecimal guidingPrice = period.getGuidingPrice();
            // 成本价/指导价不能为空
            if (Objects.isNull(primePrice) || Objects.isNull(guidingPrice)) {
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
            // 不是免费版的则要校验
            if (Objects.equals(version.getVersionType(), VersionConstant.VersionType.CHARGE)) {
                // 成本价/指导价不能为0
                if (Objects.equals(primePrice, BigDecimal.ZERO) || Objects.equals(guidingPrice, BigDecimal.ZERO)) {
                    throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
                }
                // 指导价不可以小于成本价
                if (guidingPrice.compareTo(primePrice) < 0) {
                    throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
                }
            }
            period.setVersionId(versionId);
            versionPeriodService.save(period);

            // 4.新增代理配置详情
            VersionAgentConfigDetail agentConfigDetail = new VersionAgentConfigDetail();
            agentConfigDetail.setVersionAgentConfigId(agentConfig.getId());
            agentConfigDetail.setPeriodId(period.getPeriodId());
            // 默认代理价=成本价
            agentConfigDetail.setAgentPrice(primePrice);
            versionAgentConfigDetailService.save(agentConfigDetail);
        });

        List<VersionFunction> versionFunctions = new ArrayList<>();
        funcIdList.forEach(funcId -> {
            // 5.新增版本功能关联
            VersionFunction versionFunction = new VersionFunction();
            versionFunction.setFuncId(funcId);
            versionFunction.setVersionId(versionId);
            versionFunctions.add(versionFunction);
        });
        versionFunctionService.saveBatch(versionFunctions);

        // 添加版本功能缓存
        List<String> funcIdListStr = funcIdList.stream().map(String::valueOf).collect(Collectors.toList());
        redisService.sAddPipeline(RedisConstant.VERSION_FUNS_KEY + versionId, funcIdListStr);
    }

    private void setDefaultFunction(List<Long> funcIdList) {
        if (!CollectionUtils.containsAny(funcIdList, VersionFunctionConstant.FUNC_LIST_FENCE_TYPE)) {
            funcIdList.add(VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE);
        }
        if (!CollectionUtils.containsAny(funcIdList, VersionFunctionConstant.FUNC_LIST_TRACK_RANGE)) {
            funcIdList.add(VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(VersionUpdateDTO versionUpdateDTO) {
        Map<Long, VersionPeriodUpdateDTO> updateDTOMap = new HashMap<>();
        versionUpdateDTO.getPeriodUpdateDTOs().forEach(val -> {
            // 指导价不可以小于成本价
            if (val.getGuidingPrice().compareTo(val.getPrimePrice()) < 0) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
            updateDTOMap.put(val.getPeriodId(), val);
        });
        Long versionId = versionUpdateDTO.getVersionId();
        Version version = versionMapper.selectById(versionId);
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 更新版本
        if (StrUtil.isNotBlank(versionUpdateDTO.getVersionName())) {
            version.setVersionName(versionUpdateDTO.getVersionName());
        }
        if (StrUtil.isNotBlank(versionUpdateDTO.getVersionContent())) {
            version.setVersionContent(versionUpdateDTO.getVersionContent());
        }
        versionMapper.updateById(version);

        // 更新版本周期
        LambdaQueryWrapper<VersionPeriod> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VersionPeriod::getVersionId, versionId);
        List<VersionPeriod> versionPeriods = versionPeriodService.list(queryWrapper);

        // 已经在库里的，找到对应周期则修改，找不到则认为已删除
        for (VersionPeriod period : versionPeriods) {
            Long periodId = period.getPeriodId();
            if (updateDTOMap.containsKey(periodId)) {
                period = BeanUtil.copyToEntity(updateDTOMap.get(periodId), VersionPeriod.class);
            } else {
                period.setDeleted(YesOrNoConstant.YES);
            }
            versionPeriodService.updateById(period);
        }
        // 不在库里的，需要新增周期
        List<Long> periodIds = versionPeriods.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList());
        for (Map.Entry<Long, VersionPeriodUpdateDTO> map : updateDTOMap.entrySet()) {
            if (!periodIds.contains(map.getKey())) {
                VersionPeriod period = BeanUtil.copyToEntity(map.getValue(), VersionPeriod.class);
                period.setVersionId(versionId);
                versionPeriodService.save(period);
            }
        }

        // 更新版本功能
        List<Long> funcIdList = versionUpdateDTO.getFuncIdList();
        if (CollUtil.isNotEmpty(funcIdList)) {
            setDefaultFunction(funcIdList);
            // 软删除旧版本功能
            LambdaUpdateWrapper<VersionFunction> versionFunctionUpdate = Wrappers.lambdaUpdate(VersionFunction.class)
                    .set(VersionFunction::getDeleted, YesOrNoConstant.YES)
                    .eq(VersionFunction::getVersionId, versionId);
            versionFunctionService.update(versionFunctionUpdate);
            // 添加版本功能集
            List<VersionFunction> needSaveList = new ArrayList<>();
            List<String> funcIdListStr = new ArrayList<>();
            for (Long funcId : funcIdList) {
                VersionFunction needSave = new VersionFunction();
                needSave.setVersionId(versionId);
                needSave.setFuncId(funcId);
                needSaveList.add(needSave);
                funcIdListStr.add(String.valueOf(funcId));
            }
            versionFunctionService.saveBatch(needSaveList);
            // 更新版本功能缓存，先删后加
            updateVersionCache(versionId, funcIdListStr);
        }
        List<Integer> machineTypeIdList = versionUpdateDTO.getMachineTypeIdList();
        if (CollUtil.isNotEmpty(machineTypeIdList)) {
            List<VersionMachinetype> versionMachinetypeList = Lists.newArrayList();
            for (Integer machineTypeId : machineTypeIdList) {
                VersionMachinetype versionMachinetype = new VersionMachinetype();
                versionMachinetype.setVersionId(versionId);
                versionMachinetype.setMachineTypeId(machineTypeId);
                versionMachinetypeList.add(versionMachinetype);
            }
            versionMachinetypeService.saveBatch(versionMachinetypeList);
        }

    }

    @SuppressWarnings("unchecked")
    private void updateVersionCache(Long versionId, List<String> funcIdListStr) {
        String key = RedisConstant.VERSION_FUNS_KEY + versionId;

        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer valueSerializer = redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            byte[] keyByte = keySerializer.serialize(key);
            connection.del(keyByte);
            for (String val : funcIdListStr) {
                byte[] valByte = valueSerializer.serialize(val);
                connection.sAdd(keyByte, valByte);
            }
            return null;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long versionId) {
        Version version = versionMapper.selectById(versionId);
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 还有关联版本的设备，则不可删除
        Boolean exist = saasCarVersionService.exist(versionId);
        if (exist) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 逻辑删除版本
        versionMapper.deleteById(version);
        // 逻辑删除版本功能
        LambdaUpdateWrapper<VersionFunction> versionFunctionUpdate = Wrappers.lambdaUpdate(VersionFunction.class)
                .set(VersionFunction::getDeleted, YesOrNoConstant.YES)
                .eq(VersionFunction::getVersionId, versionId);
        versionFunctionService.update(versionFunctionUpdate);
        // 逻辑删除版本周期
        LambdaQueryWrapper<VersionPeriod> periodWrapper = new LambdaQueryWrapper<>();
        periodWrapper.eq(VersionPeriod::getVersionId, versionId);
        versionPeriodService.remove(periodWrapper);
        // 逻辑删除版本代理配置
        LambdaUpdateWrapper<VersionAgentConfig> agentConfigWrapper = new LambdaUpdateWrapper<>();
        agentConfigWrapper.eq(VersionAgentConfig::getVersionId, versionId);
        versionAgentConfigService.remove(agentConfigWrapper);
        // 删除版本功能缓存
        redisService.del(RedisConstant.VERSION_FUNS_KEY + versionId);
    }

    @Override
    public VersionVO queryById(Long versionId) {
        // 查询版本
        Version version = versionMapper.selectById(versionId);
        VersionVO versionVO = BeanUtil.copyToEntity(version, VersionVO.class);
        // 查询版本周期
        LambdaQueryWrapper<VersionPeriod> periodQuery = new LambdaQueryWrapper<>();
        periodQuery.eq(VersionPeriod::getVersionId, versionId);
        List<VersionPeriod> periods = versionPeriodService.list(periodQuery);
        versionVO.setPeriodVOList(BeanUtil.copyToList(periods, VersionPeriodVO.class));
        // 查询版本功能
        LambdaQueryWrapper<VersionFunction> functionQuery = Wrappers.lambdaQuery(VersionFunction.class)
                .eq(VersionFunction::getVersionId, versionId);
        List<VersionFunction> list = versionFunctionService.list(functionQuery);
        List<Long> funcIds = list.stream().map(VersionFunction::getFuncId).collect(Collectors.toList());
        versionVO.setFuncIdList(funcIds);
        Map<Long, List<VersionMachineTypeVO>> versionMachineTypeMap = listVersionMachineTypeMap(Lists.newArrayList(version));
        versionVO.setVersionMachineTypeVOList(versionMachineTypeMap.get(versionId));
        return versionVO;
    }

    @Override
    public Page<VersionVO> getOnSaleList(VersionQueryDTO req, TokenUser tokenUser) {
        req.setEntId(Optional.ofNullable(req.getEntId()).orElse(tokenUser.getEntId()));
        req.setOnSale(YesOrNoConstant.YES);
        req.setVersionType(null);
        Page<VersionVO> list = this.getList(req);
        if (CollectionUtils.isEmpty(list.getRecords())){
            return list;
        }

        Map<Integer, String> translateMap = languageTransService.translateByCodes(VersionNameTranslate.TRANS_CODE_LIST, tokenUser.getLang());
        list.getRecords().forEach(record -> {
            Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(record.getVersionName());
            Optional.ofNullable(code)
                    .map(translateMap::get)
                    .filter(StringUtil::isNotBlank)
                    .ifPresent(record::setVersionName);
        });

        // 重置为免费版本
//        list.getRecords().forEach(item->{
//            if (VersionConstant.VersionType.CHARGE.equals(item.getVersionType())){
//                List<VersionPeriodVO> periodVOList = item.getPeriodVOList();
//                VersionPeriodVO versionPeriodVO = periodVOList.stream().filter(per -> per.getLifetime().equals(YesOrNoConstant.YES)).findFirst().orElse(null);
//                versionPeriodVO.setGuidingPrice(new BigDecimal(0));
//                versionPeriodVO.setPrimePrice(new BigDecimal(0));
//                item.setPeriodVOList(Lists.newArrayList(versionPeriodVO));
//            }
//            item.setVersionType(VersionConstant.VersionType.FREE);
//        });
        // 版本过滤
        if (Objects.nonNull(req.getMachineTypeId())){
            List<Long> versionIds = versionMachinetypeService.getVersionIdByMachineTypeId(req.getMachineTypeId());
            if (CollectionUtils.isNotEmpty(versionIds)){
                List<VersionVO> records = list.getRecords();
                records = records.stream().filter(record -> versionIds.contains(record.getVersionId())).collect(Collectors.toList());
                list.setRecords(records);
                list.setTotal(records.size());
            } else {
                throw new BaseException(ErrorTranslateCode.NO_VERSION_AVA_ERROR);
            }
        }
        return list;
    }

    @Override
    public VersionVO getVersionByImei(String imei, TokenUser tokenUser){
        Long entId = tokenUser.getEntId();
        CarDto carDto = carService.getByImei(imei);
        if (Objects.isNull(carDto)){
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        String deviceKey = RedisUtil.getDeviceVersionKey(carDto.getCarId());
        Object versionIdObj = redisUtils.get(deviceKey);
        Long versionId;
        if (Objects.isNull(versionIdObj)) {
            SaasCarVersion saasCarVersion = saasCarVersionService.getByCarId(carDto.getCarId());
            if (Objects.isNull(saasCarVersion)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            versionId = saasCarVersion.getVersionId();
        } else {
            versionId = Long.valueOf(versionIdObj.toString());
        }
        Version version = versionMapper.selectById(versionId);
        if (Objects.isNull(version)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<VersionVO> versionVoList = BeanUtil.copyToList(Lists.newArrayList(version), VersionVO.class);
        List<Long> versionIds = Lists.newArrayList(version.getVersionId());
        List<VersionVO> result = new ArrayList<>();
        // 版本周期
        LambdaQueryWrapper<VersionPeriod> periodQuery = new LambdaQueryWrapper<>();
        periodQuery.in(VersionPeriod::getVersionId, versionIds);
        periodQuery.eq(VersionPeriod::getDeleted, YesOrNoConstant.NO);
        List<VersionPeriod> periodList = versionPeriodService.list(periodQuery);
        List<Long> periodIds = periodList.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList());
        // 查询版本功能
        LambdaQueryWrapper<VersionFunction> functionQuery = Wrappers.lambdaQuery(VersionFunction.class)
                .in(VersionFunction::getVersionId, versionIds);
        List<VersionFunction> versionFunctionList = versionFunctionService.list(functionQuery);

        // 版本代理配置
        LambdaQueryWrapper<VersionAgentConfig> agentConfigQuery = Wrappers.lambdaQuery(VersionAgentConfig.class)
                .eq(VersionAgentConfig::getEntId, entId)
                .in(VersionAgentConfig::getVersionId, versionIds);
        List<VersionAgentConfig> agentConfigList = versionAgentConfigService.list(agentConfigQuery);

        List<Long> agentConfigId = agentConfigList.stream().map(VersionAgentConfig::getId).collect(Collectors.toList());

        List<VersionAgentConfigDetail> agentConfigDetailList = Lists.newLinkedList();
        if (CollectionUtils.isNotEmpty(agentConfigId) && CollectionUtils.isNotEmpty(periodIds)){
            // 版本代理配置详情
            LambdaQueryWrapper<VersionAgentConfigDetail> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionAgentConfigDetail.class)
                    .in(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfigId)
                    .in(VersionAgentConfigDetail::getPeriodId, periodIds);
            agentConfigDetailList = versionAgentConfigDetailService.list(agentConfigDetailQuery);
        }
        final List<VersionAgentConfigDetail> agentConfigDetailListFinal = agentConfigDetailList;
        versionVoList.forEach(val -> {
            List<VersionPeriod> periods = periodList.stream().filter(per -> per.getVersionId().equals(val.getVersionId())).collect(Collectors.toList());
            val.setPeriodVOList(BeanUtil.copyToList(periods, VersionPeriodVO.class));

            List<VersionFunction> list = versionFunctionList.stream().filter(ver -> ver.getVersionId().equals(val.getVersionId())).collect(Collectors.toList());
            List<Long> funcIds = list.stream().map(VersionFunction::getFuncId).collect(Collectors.toList());
            val.setFuncIdList(funcIds);

            VersionAgentConfig agentConfig = agentConfigList.stream()
                    .filter(agent -> agent.getVersionId().equals(val.getVersionId())).findFirst().orElse(null);

            if (Objects.nonNull(agentConfig)) {
                val.setAgentConfigVO(BeanUtil.copyToEntity(agentConfig, VersionAgentConfigQueryListVO.class));

                List<Long> periodListTemp = periods.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList());
                List<VersionAgentConfigDetail> agentConfigDetails = agentConfigDetailListFinal.stream()
                        .filter(agent -> agent.getVersionAgentConfigId().equals(agentConfig.getId()) &&
                                periodListTemp.contains(agent.getPeriodId()))
                        .collect(Collectors.toList());
                val.setAgentConfigDetailVOList(BeanUtil.copyToList(agentConfigDetails, VersionAgentConfigDetailVO.class));
                result.add(val);
            }
        });
        return versionVoList.get(0);
    }

    @Override
    public VersionVO getVersionByImeis(List<String> imeis, TokenUser tokenUser){
        List<CarDto> byImeis = carService.getByImeis(imeis);
        if (CollectionUtils.isEmpty(byImeis)){
            return null;
        }
        return this.getVersionByImei(byImeis.get(0).getImei(), tokenUser);
    }

    @Override
    public Version getOnSaleFreeVersion() {
        LambdaQueryWrapper<Version> wrapper = Wrappers.lambdaQuery(Version.class)
                .eq(Version::getOnSale, YesOrNoConstant.YES)
                .eq(Version::getVersionType, VersionConstant.VersionType.FREE);
        return versionMapper.selectOne(wrapper);
    }

    @Override
    public Page<VersionVO> getList(VersionQueryDTO versionQueryDTO) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        Long entId = versionQueryDTO.getEntId();
        LambdaQueryWrapper<Version> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(versionQueryDTO.getVersionName())) {
            queryWrapper.like(Version::getVersionName, versionQueryDTO.getVersionName());
        }
        if (Objects.nonNull(versionQueryDTO.getVersionType())) {
            queryWrapper.eq(Version::getVersionType, versionQueryDTO.getVersionType());
        }
        if (StrUtil.isNotBlank(versionQueryDTO.getVersionContent())) {
            queryWrapper.eq(Version::getVersionContent, versionQueryDTO.getVersionContent());
        }
        if (Objects.nonNull(versionQueryDTO.getOnSale())) {
            queryWrapper.eq(Version::getOnSale, versionQueryDTO.getOnSale());
        }
        queryWrapper.orderByAsc(Version::getSort);
        Page<Version> page = new Page<>(versionQueryDTO.getPageIndex(), versionQueryDTO.getPageSize());
        Page<Version> selectPage = versionMapper.selectPage(page, queryWrapper);
        List<Version> versions = selectPage.getRecords();
        // 翻译
        Map<Integer, String> translateMap = languageTransService.translateByCodes(VersionNameTranslate.TRANS_CODE_LIST, tokenUser.getLang());
        versions.forEach(record -> {
            Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(record.getVersionName());
            Optional.ofNullable(code)
                    .map(translateMap::get)
                    .filter(StringUtil::isNotBlank)
                    .ifPresent(record::setVersionName);
        });

        if (CollectionUtils.isEmpty(versions)){
            Page<VersionVO> pageResult = new Page<>(versionQueryDTO.getPageIndex(), versionQueryDTO.getPageSize(), selectPage.getTotal());
            pageResult.setRecords(Collections.EMPTY_LIST);
            return pageResult;
        }
        List<VersionVO> versionVoList = BeanUtil.copyToList(versions, VersionVO.class);
        List<VersionVO> result = new ArrayList<>();
        List<Long> versionIds = versionVoList.stream().map(vr -> vr.getVersionId()).collect(Collectors.toList());
        // 版本周期
        LambdaQueryWrapper<VersionPeriod> periodQuery = new LambdaQueryWrapper<>();
        periodQuery.in(VersionPeriod::getVersionId, versionIds);
        periodQuery.eq(VersionPeriod::getDeleted, YesOrNoConstant.NO);
        List<VersionPeriod> periodList = versionPeriodService.list(periodQuery);
        List<Long> periodIds = periodList.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList());
        // 查询版本功能
        LambdaQueryWrapper<VersionFunction> functionQuery = Wrappers.lambdaQuery(VersionFunction.class)
                .in(VersionFunction::getVersionId, versionIds);
        List<VersionFunction> versionFunctionList = versionFunctionService.list(functionQuery);

        // 版本代理配置
        LambdaQueryWrapper<VersionAgentConfig> agentConfigQuery = Wrappers.lambdaQuery(VersionAgentConfig.class)
//                .eq(VersionAgentConfig::getEntId, entId)
                .in(VersionAgentConfig::getVersionId, versionIds);
        List<VersionAgentConfig> agentConfigList = versionAgentConfigService.list(agentConfigQuery);

        List<Long> agentConfigId = agentConfigList.stream().map(VersionAgentConfig::getId).collect(Collectors.toList());

        List<VersionAgentConfigDetail> agentConfigDetailList = Lists.newLinkedList();
        if (CollectionUtils.isNotEmpty(agentConfigId) && CollectionUtils.isNotEmpty(periodIds)){
            // 版本代理配置详情
            LambdaQueryWrapper<VersionAgentConfigDetail> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionAgentConfigDetail.class)
                    .in(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfigId)
                    .in(VersionAgentConfigDetail::getPeriodId, periodIds);
            agentConfigDetailList = versionAgentConfigDetailService.list(agentConfigDetailQuery);
        }
        final List<VersionAgentConfigDetail> agentConfigDetailListFinal = agentConfigDetailList;
        // todo 修改成批量的方式，接口太慢了
        final Map<Long, List<VersionMachineTypeVO>> versionMachineTypeMap= listVersionMachineTypeMap(versions);
        versionVoList.forEach(val -> {
            List<VersionPeriod> periods = periodList.stream()
                    .filter(per -> per.getVersionId().equals(val.getVersionId()))
                    .sorted(Comparator.comparing(VersionPeriod::getLifetime))
                    .collect(Collectors.toList());
            val.setPeriodVOList(BeanUtil.copyToList(periods, VersionPeriodVO.class));

            List<VersionFunction> list = versionFunctionList.stream().filter(ver -> ver.getVersionId().equals(val.getVersionId())).collect(Collectors.toList());
            List<Long> funcIds = list.stream().map(VersionFunction::getFuncId).collect(Collectors.toList());
            val.setFuncIdList(funcIds);

            // 版本代理配置
//            LambdaQueryWrapper<VersionAgentConfig> agentConfigQuery = Wrappers.lambdaQuery(VersionAgentConfig.class)
//                    .eq(VersionAgentConfig::getEntId, entId)
//                    .eq(VersionAgentConfig::getVersionId, val.getVersionId());
//            VersionAgentConfig agentConfig = versionAgentConfigService.getOne(agentConfigQuery);
            VersionAgentConfig agentConfig = agentConfigList.stream()
                    .filter(agent -> agent.getVersionId().equals(val.getVersionId())).findFirst().orElse(null);

            if (Objects.nonNull(agentConfig)) {
                val.setAgentConfigVO(BeanUtil.copyToEntity(agentConfig, VersionAgentConfigQueryListVO.class));
                // 版本代理配置详情
//                LambdaQueryWrapper<VersionAgentConfigDetail> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionAgentConfigDetail.class)
//                        .eq(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfig.getId())
//                        .in(VersionAgentConfigDetail::getPeriodId, periods.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList()));
//                List<VersionAgentConfigDetail> agentConfigDetails = versionAgentConfigDetailService.list(agentConfigDetailQuery);
                List<Long> periodListTemp = periods.stream().map(VersionPeriod::getPeriodId).collect(Collectors.toList());
                List<VersionAgentConfigDetail> agentConfigDetails = agentConfigDetailListFinal.stream()
                        .filter(agent -> agent.getVersionAgentConfigId().equals(agentConfig.getId()) &&
                                periodListTemp.contains(agent.getPeriodId()))
                        .collect(Collectors.toList());
                val.setAgentConfigDetailVOList(BeanUtil.copyToList(agentConfigDetails, VersionAgentConfigDetailVO.class));
            }
            val.setVersionMachineTypeVOList(versionMachineTypeMap.get(val.getVersionId()));
            result.add(val);
        });
        Page<VersionVO> pageResult = new Page<>(versionQueryDTO.getPageIndex(), versionQueryDTO.getPageSize(), selectPage.getTotal());
        pageResult.setRecords(result);
        return pageResult;
    }

    private Map<Long, List<VersionMachineTypeVO>> listVersionMachineTypeMap(List<Version> versions) {
        List<Long> versionIds = versions.stream().map(Version::getVersionId).distinct().collect(Collectors.toList());

        LambdaQueryWrapper<VersionMachinetype> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionMachinetype.class)
                .in(VersionMachinetype::getVersionId, versionIds);
//                .eq(VersionMachinetype::getDeleted, YesOrNoConstant.NO);

        List<VersionMachinetype> versionMachinetypeList = versionMachinetypeService.list(agentConfigDetailQuery);
        if (CollectionUtils.isEmpty(versionMachinetypeList)){
            return Maps.newHashMap();
        }
        List<Integer> machineTypeIds = versionMachinetypeList.stream().map(VersionMachinetype::getMachineTypeId).distinct().collect(Collectors.toList());
        Map<Long, List<VersionMachineTypeVO>> versionMachineTypeMap = Maps.newHashMap();
        List<VersionMachineTypeVO> versionMachineTypeVOS = deviceService.listMachineTypeByIds(machineTypeIds);
        Map<Integer, VersionMachineTypeVO> typeMap = versionMachineTypeVOS.stream().collect(Collectors.toMap(VersionMachineTypeVO::getMachineTypeId, machineTypeVO -> machineTypeVO));
        for (VersionMachinetype versionMachinetype : versionMachinetypeList) {
            VersionMachineTypeVO versionMachineTypeVO = typeMap.get(versionMachinetype.getMachineTypeId());
            List<VersionMachineTypeVO> temp = versionMachineTypeMap.get(versionMachinetype.getVersionId());
            if (CollectionUtils.isEmpty(temp)){
                temp = Lists.newLinkedList();
            }
            temp.add(versionMachineTypeVO);
            versionMachineTypeMap.put(versionMachinetype.getVersionId(), temp);
        }
        return versionMachineTypeMap;
    }

    @Override
    public VersionOverviewVO versionOverview(TokenUser tokenUser) {
        Long entId = tokenUser.getEntId();
        EnterpriseDTO parentEnt = enterpriseService.getParentEntById(entId);

        ProductVersionQueryDto build = ProductVersionQueryDto
                .builder()
                .onSale(YesOrNoConstant.YES)
                .entId(parentEnt.getEntId()
                ).build();
        //todo 待优化
        List<ProductVersionDto> productVersionList = versionMapper.getProductVersionList(build);

        // 查询所有功能
        List<Function> functionList = FunctionCacheJob.getFunctionByBuzType(FunctionBuzTypeConstant.toB);
//        if (redisService.haskey(RedisConstant.SAAS_TOB_FUNCTION_ALL)) {
//            functionList = JSON.parseArray(redisService.get(RedisConstant.SAAS_TOB_FUNCTION_ALL), Function.class);
//        } else {
//            LambdaQueryWrapper<Function> functionQuery = Wrappers.lambdaQuery(Function.class)
//                    .eq(Function::getBuzType, FunctionBuzTypeConstant.toB)
//                    .orderByAsc(Function::getFuncId);
//            functionList = functionService.list(functionQuery);
//            redisService.add(RedisConstant.SAAS_TOB_FUNCTION_ALL, JSON.toJSONString(functionList), 10);
//        }

        List<Function> finalFunctionList = functionList;
        // 构建版本功能树
        Future<List<FunctionTreeBuilder.TreeNode>> future = functionPackageThreadPoolExecutor.submit(() -> FunctionTreeBuilder.buildTreeWithMarks(productVersionList, finalFunctionList));

        VersionOverviewVO resultVo = new VersionOverviewVO();

        Map<Long, VersionListVo> uniqueVersionMap = productVersionList.stream()
                .map(productVersionDto -> VersionListVo.builder()
                        .versionId(productVersionDto.getVersionId())
                        .versionNo(productVersionDto.getVersionNo())
                        .versionName(productVersionDto.getVersionName())
                        .versionType(productVersionDto.getVersionType())
                        .versionContent(productVersionDto.getVersionContent())
                        .onSale(productVersionDto.getOnSale())
                        .agentPrice(productVersionDto.getAgentPrice())
                        .build())
                .collect(Collectors.toMap(
                        VersionListVo::getVersionId,
                        vo -> vo,
                        (oldValue, newValue) -> oldValue
                ));
        List<VersionListVo> listVos = new ArrayList<>(uniqueVersionMap.values());
        resultVo.setVersionList(listVos);

        // 获取树结构结果
        try {
            resultVo.setFunctionTreeList(future.get());
        } catch (InterruptedException | ExecutionException e) {
            log.error("Error getting tree structure", e);
        }
        return resultVo;


        /**
         * 旧代码实现的整体耗时是300+ms；优化后耗时是200+ms.提升效果并不明显，暂时保留旧代码。
         */
//
//        LambdaQueryWrapper<Version> versionQuery = Wrappers.lambdaQuery(Version.class)
//                .eq(Version::getOnSale, YesOrNoConstant.YES);
//        List<Version> versions = versionMapper.selectList(versionQuery);
//
//        List<Long> versionIdList = versions.stream()
//                .map(Version::getVersionId)
//                .collect(Collectors.toList());
//        LambdaQueryWrapper<VersionFunction> versionFunctionQuery = Wrappers.lambdaQuery(VersionFunction.class)
//                .in(VersionFunction::getVersionId, versionIdList);
//        List<VersionFunction> versionFunctionList = versionFunctionService.list(versionFunctionQuery);
//        Map<Long/* 版本id */, List<VersionFunction>/* 功能列表 */> versionFunctionMap = versionFunctionList.stream()
//                .collect(Collectors.toMap(VersionFunction::getVersionId,
//                        versionFunction -> {
//                            List<VersionFunction> value = new ArrayList<>();
//                            value.add(versionFunction);
//                            return value;
//                        },
//                        (oldVal, newVal) -> {
//                            oldVal.addAll(newVal);
//                            return oldVal;
//                        }));
//
//        Map<Long, BigDecimal> agentPriceMap = versionAgentConfigDetailService.getAgentPrice(versionIdList, parentEnt.getEntId(), YesOrNoConstant.NO);
//

        //        for (Version version : versions) {
//            Long versionId = version.getVersionId();
//            VersionListVo vo = BeanUtil.copyToEntity(version, VersionListVo.class);
//            BigDecimal agentPrice = agentPriceMap.get(versionId);
//            if (Objects.nonNull(agentPrice)) {
//                vo.setAgentPrice(agentPrice);
//            }
//            listVos.add(vo);
//
//            List<VersionFunction> functionList = versionFunctionMap.getOrDefault(versionId, Collections.emptyList());
//            for (VersionFunction function : functionList) {
//                List<Long> funcIds = versionIdAndFuncIdMap.computeIfAbsent(function.getVersionId(), val -> new ArrayList<>());
//                Long funcId = function.getFuncId();
//                if (VersionFunctionConstant.FUNC_LIST_FENCE_TYPE.contains(funcId)
//                        || VersionFunctionConstant.FUNC_LIST_TRACK_RANGE.contains(funcId)) {
//                    List<Long> specialList = versionIdAndSpecialFuncIdMap.computeIfAbsent(function.getVersionId(), val -> new ArrayList<>());
//                    specialList.add(funcId);
//                } else {
//                    funcIds.add(funcId);
//                }
//            }
//        }

//        Map<Long/* 版本id */, List<Long>/* 特殊功能id列表 */> versionIdAndSpecialFuncIdMap = new HashMap<>(productVersionList.size());
//        Map<Long/* 版本id */, List<Long>/* 功能id列表 */> versionIdAndFuncIdMap = new HashMap<>(productVersionList.size());

//        productVersionList.forEach(productVersionDto -> {
//            Long versionId = productVersionDto.getVersionId();
//            BigDecimal agentPrice = productVersionDto.getAgentPrice();
//            if (Objects.nonNull(agentPrice)) {
//                vo.setAgentPrice(agentPrice);
//            }
//            listVos.add(vo);
//
//            List<VersionFunction> functionList = versionFunctionMap.getOrDefault(versionId, Collections.emptyList());
//            functionList.forEach(function -> {
//                Long funcId = function.getFuncId();
//                // 优化：直接使用versionId作为key初始化map，减少computeIfAbsent的调用次数
//                List<Long> funcIds = versionIdAndFuncIdMap.computeIfAbsent(versionId, k -> new ArrayList<>());
//                List<Long> specialList = versionIdAndSpecialFuncIdMap.computeIfAbsent(versionId, k -> new ArrayList<>());
//
//                if (VersionFunctionConstant.FUNC_LIST_FENCE_TYPE.contains(funcId)
//                        || VersionFunctionConstant.FUNC_LIST_TRACK_RANGE.contains(funcId)) {
//                    specialList.add(funcId);
//                } else {
//                    funcIds.add(funcId);
//                }
//            });
//        });




//
//        // 查询所有功能
//        LambdaQueryWrapper<Function> functionQuery = Wrappers.lambdaQuery(Function.class)
//                .eq(Function::getBuzType, FunctionBuzTypeConstant.toB)
//                .orderByAsc(Function::getFuncId);
//        List<Function> list = functionService.list(functionQuery);
//
//        Map<Long/* 功能id */, VersionOverviewFunctionTreeVo> funcIdAndObjMap = list.stream()
//                .collect(Collectors.toMap(Function::getFuncId, val -> BeanUtil.copyToEntity(val, VersionOverviewFunctionTreeVo.class)));
//
//
//        // 创建根节点列表
//        List<VersionOverviewFunctionTreeVo> rootFunctionTreeVoList = new ArrayList<>();
//        for (Map.Entry<Long, VersionOverviewFunctionTreeVo> map : funcIdAndObjMap.entrySet()) {
//            Long funcId = map.getKey();
//            VersionOverviewFunctionTreeVo treeVo = map.getValue();
//            if (treeVo.getParentId() == 0) {
//                rootFunctionTreeVoList.add(treeVo);
//            } else {
//                Long parentId = treeVo.getParentId();
//                // 将功能添加到其父功能的children列表中
//                VersionOverviewFunctionTreeVo parentFunction = funcIdAndObjMap.get(parentId);
//                if (parentFunction != null) {
//                    List<VersionOverviewFunctionTreeVo> children = parentFunction.getChildren();
//                    children.add(treeVo);
//                }
//            }
//            // 标记版本所拥有的功能
//            List<VersionOverviewFunctionMarkVo> markVoList = treeVo.getMarkVoList();
//            for (Map.Entry<Long, List<Long>> versionIdAndFuncId : versionIdAndFuncIdMap.entrySet()) {
//                VersionOverviewFunctionMarkVo markVo = new VersionOverviewFunctionMarkVo();
//                markVo.setVersionId(versionIdAndFuncId.getKey());
//                markVo.setIncludeFlag(String.valueOf(versionIdAndFuncId.getValue().contains(funcId) ? YesOrNoConstant.YES : YesOrNoConstant.NO));
//                markVoList.add(markVo);
//            }
//        }
//
//        List<Long> specialFuncIdList = versionIdAndSpecialFuncIdMap.values()
//                .stream()
//                .flatMap(Collection::stream)
//                .distinct()
//                .collect(Collectors.toList());
//        specialFuncIdList.add(VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE);
//        specialFuncIdList.add(VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY);
//        List<Function> functionList = functionService.getListByIds(specialFuncIdList);
//        Map<Long/* 功能id */, String/* 功能名称 */> functionNameMap = functionList.stream()
//                .collect(Collectors.toMap(Function::getFuncId, Function::getFuncName));
//        for (VersionOverviewFunctionTreeVo rootFunction : rootFunctionTreeVoList) {
//            Long funcId = rootFunction.getFuncId();
//            if (Objects.equals(funcId, VersionFunctionConstant.FUNC_POSITION)) {
//                List<VersionOverviewFunctionTreeVo> children = rootFunction.getChildren();
//                for (VersionOverviewFunctionTreeVo child : children) {
//                    if (Objects.equals(child.getFuncId(), VersionFunctionConstant.FUNC_FENCE)) {
//                        List<VersionOverviewFunctionMarkVo> markVoList = child.getMarkVoList();
//                        for (VersionOverviewFunctionMarkVo markVo : markVoList) {
//                            List<Long> fenceTypeFuncId = versionIdAndSpecialFuncIdMap.get(markVo.getVersionId());
//                            if (Objects.nonNull(fenceTypeFuncId)) {
//                                Long maxFenceTypeFuncId = fenceTypeFuncId.stream()
//                                        .filter(VersionFunctionConstant.FUNC_LIST_FENCE_TYPE::contains)
//                                        .max(Comparator.comparingLong(val -> val))
//                                        .orElse(VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE);
//                                markVo.setIncludeFlag(functionNameMap.get(maxFenceTypeFuncId));
//                            }
//                        }
//                        child.setChildren(Collections.emptyList());
//                    }
//                }
//            }
//            if (Objects.equals(funcId, VersionFunctionConstant.FUNC_TRACK)) {
//                List<VersionOverviewFunctionTreeVo> children = rootFunction.getChildren();
//                for (VersionOverviewFunctionTreeVo child : children) {
//                    if (Objects.equals(child.getFuncId(), VersionFunctionConstant.FUNC_TRACK_RANGE)) {
//                        List<VersionOverviewFunctionMarkVo> markVoList = child.getMarkVoList();
//                        for (VersionOverviewFunctionMarkVo markVo : markVoList) {
//                            List<Long> trackRanceFuncId = versionIdAndSpecialFuncIdMap.get(markVo.getVersionId());
//                            if (Objects.nonNull(trackRanceFuncId)) {
//                                Long maxTrackRangeFuncId = trackRanceFuncId.stream()
//                                        .filter(VersionFunctionConstant.FUNC_LIST_TRACK_RANGE::contains)
//                                        .max(Comparator.comparingLong(val -> val))
//                                        .orElse(VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY);
//                                markVo.setIncludeFlag(functionNameMap.get(maxTrackRangeFuncId));
//                            }
//                        }
//                        child.setChildren(Collections.emptyList());
//                    }
//                }
//            }
//        }
//
//        // 对根节点列表进行排序
//        rootFunctionTreeVoList.sort(Comparator.comparingInt(VersionOverviewFunctionTreeVo::getSort));
//
//        VersionOverviewVO resultVo = new VersionOverviewVO();
//        resultVo.setVersionList(listVos);
//        resultVo.setFunctionTreeList(rootFunctionTreeVoList);
//
//
//        return resultVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOnSale(VersionUpdateStatusDTO versionUpdateStatusDTO) {
        // 一旦启用之后就不能禁用
        if (versionUpdateStatusDTO.getOnSale().equals(OnSaleConstant.OFF)){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Version version = versionMapper.selectById(versionUpdateStatusDTO.getVersionId());
        if (Objects.isNull(version)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (Objects.equals(versionUpdateStatusDTO.getOnSale(), YesOrNoConstant.YES)) {
            LambdaQueryWrapper<Version> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Version::getOnSale, YesOrNoConstant.YES);
            queryWrapper.eq(Version::getDeleted, YesOrNoConstant.NO);
            List<Version> list = this.list(queryWrapper);
            // 所有版本最多只能上架3个
//            if (list.size() >= 3) {
//                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
//            }
            // 判断是免费使用的版本，则最多只能上架一个
//            if (Objects.equals(version.getVersionType(), VersionConstant.VersionType.FREE)) {
//                Version dbFreeVersion = list.stream()
//                        .filter(val -> Objects.equals(val.getVersionType(), VersionConstant.VersionType.FREE))
//                        .findFirst()
//                        .orElse(null);
//                if (Objects.nonNull(dbFreeVersion)) {
//                    throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
//                }
//            }
        }
        version.setOnSale(versionUpdateStatusDTO.getOnSale());
        versionMapper.updateById(version);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(List<VersionUpdateStatusDTO> dtoList) {
        List<Long> idList = dtoList.stream().map(VersionUpdateStatusDTO::getVersionId).collect(Collectors.toList());
        Map<Long, Integer> idSortMap = dtoList.stream().collect(Collectors.toMap(VersionUpdateStatusDTO::getVersionId, VersionUpdateStatusDTO::getSort));
        List<Version> versions = versionMapper.selectBatchIds(idList);
        for (Version version : versions) {
            Long versionId = version.getVersionId();
            Integer sort = idSortMap.get(versionId);
            version.setSort(sort);
        }
        this.updateBatchById(versions);
    }

    @Override
    public List<Long> getVersionIdListByFunctionId(Long functionId) {
        List<Long> versionIds = Lists.newArrayList();
        Set<String> basicVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.BASE_VERSION_ID);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(basicVersionFunctionIds) && basicVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.BASE_VERSION_ID);
        }
        Set<String> standardVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.STANDAR_VERSION_ID);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(standardVersionFunctionIds) && standardVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.STANDAR_VERSION_ID);
        }
        Set<String> professionVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.PROFESSION_VERSION_ID);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(professionVersionFunctionIds) && professionVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.PROFESSION_VERSION_ID);
        }
        Set<String> videoVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.VIDEO_VERSION_ID);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(videoVersionFunctionIds) && videoVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.VIDEO_VERSION_ID);
        }
        return versionIds;
    }

    public Set<String> getFunctionIdSetByVersionId(Long versionId){
        return redisService.members(com.swd.ljdw.commons.util.RedisUtil.getVersionKey(versionId));
    }

}