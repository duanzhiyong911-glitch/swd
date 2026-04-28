package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.function.pack.constant.*;
import com.swd.ljdw.function.pack.entity.pojo.function.*;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.mapper.core.FunctionMapper;
import com.swd.ljdw.function.pack.schedule.FunctionCacheJob;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.SaasCarVersionService;
import com.swd.ljdw.function.pack.service.feign.UserService;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.RedisUtils;
import com.swd.ljdw.function.pack.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description C端APP-套餐
 * @Author Eric
 * @Since 2022/11/16 11:14
 */
@Service
@Slf4j
public class FunctionServiceImpl extends ServiceImpl<FunctionMapper, Function> implements FunctionService {

    @Autowired
    private FunctionMapper functionMapper;
    @Autowired
    private ClientPackageFunctionService clientPackageFunctionService;
    @Autowired
    private CarFunctionService carFunctionService;
    @Autowired
    private ServiceProviderService serviceProviderService;
    @Autowired
    private FunctionLevelService functionLevelService;
    @Autowired
    private FunctionOverlayService functionOverlayService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    public Map<String, FunctionVo> getAvailableFunction(Long carId) {
        CarFunction carFunction = carFunctionService.getByCarId(carId);
        String arrayListString = StringUtil.getArrayListString(Arrays.asList(carFunction.getFuncCodeList().split(",")));
        List<Function> functions = functionMapper.getListByFuncCode(arrayListString);
        Map<String, FunctionVo> result = new HashMap<>();
        for (Function function : functions) {
            FunctionVo functionVo = BeanUtil.copyProperties(function, FunctionVo.class);
            result.put(String.valueOf(function.getFuncId()), functionVo);
        }
        return result;
    }

//    @Override
//    public ToClientFunctionVo getPointIntervalByFuncCode(Long carId, String funcCode) {
//        return toClientFunctionDao.getPointIntervalByFuncCode(carId,funcCode);
//    }

    @Override
    public ClientTrackRangeVo getTrackUsedDay(Long carId) {
        List<ClientFunctionLevel> clientFunctionLevels = functionLevelService.getFuncParamByFuncCode(carId, FunctionIdConstant.func_track_range, DateTimeUtil.getUTCNowTime());
        // 轨迹可查范围取最大值，默认为2天
        Integer trackUsedDay = clientFunctionLevels.stream()
                .mapToInt(ClientFunctionLevel::getParam)
                .max()
                .orElse(2);
        return new ClientTrackRangeVo(trackUsedDay);
    }

    @Override
    public ClientVoiceRangeVo getVoiceUsedDay(Long carId) {
        List<ClientFunctionLevel> clientFunctionLevels = functionLevelService.getFuncParamByFuncCode(carId, FunctionIdConstant.func_voice_range, DateTimeUtil.getUTCNowTime());
        // 轨迹可查范围取最大值，默认为2天
        Integer trackUsedDay = clientFunctionLevels.stream()
                .mapToInt(ClientFunctionLevel::getParam)
                .max()
                .orElse(2);
        return new ClientVoiceRangeVo(trackUsedDay);
    }

    @Override
    public ToClientFunctionVo getVoiceBalance(Long carId, Integer voiceQuality,Long bisUserId) {
        // 获取服务商单位
        Integer voiceShowType = 0;
        if (Objects.nonNull(bisUserId)){
            ServiceProviderDTO byServiceProviderId = serviceProviderService.selectByBisUserId(bisUserId);
            if (Optional.ofNullable(byServiceProviderId).isPresent()){
                //0：M（默认），1：分钟，2：条数
                voiceShowType = byServiceProviderId.getVoiceShowType();
            }
        }
        ToClientFunctionVo functionVo;
        //voiceQuality为空默认返回普通和高清两种
        if (Objects.isNull(voiceQuality)) {
            functionVo = getAllVoiceBalance(carId,voiceShowType);
        } else if (voiceQuality.equals(VoiceConstant.HD_QUALITY_VOICE)) {
            //获取高清录音余额
            functionVo = getHDVoiceBalance(carId);
        } else {
            //获取普通录音余额
            functionVo = getGeneralVoiceBalance(carId);
        }
        Integer finalVoiceShowType = voiceShowType;
        Optional.ofNullable(functionVo).ifPresent(item->{
            functionVo.setVoiceShowType(finalVoiceShowType);
        });
        return functionVo;
    }

    /**
     * 获取普通录音和高清录音余额
     * @param carId 车辆id
     * @return ToClientFunctionVo
     */
    private ToClientFunctionVo getAllVoiceBalance(Long carId, Integer voiceShowType) {
        ToClientFunctionVo functionVo = new ToClientFunctionVo();
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        ClientVoiceBalanceVo hdVoiceBalanceVo = functionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
        if (Objects.nonNull(hdVoiceBalanceVo)) {
            Map<String, Long> hdMap = convertVoiceTimeUnits(hdVoiceBalanceVo.getVoiceTotalTime(), hdVoiceBalanceVo.getVoiceUsedTime(), hdVoiceBalanceVo.getVoiceBalance());;
            functionVo.setHdVoiceTotalTime(hdMap.get("voiceTotalTime"));
            functionVo.setHdVoiceUsedTime(hdMap.get("voiceUsedTime"));
            functionVo.setHdVoiceBalance(hdMap.get("voiceBalance"));
            functionVo.setHdUnlimited(IsUnlimitedVoiceConstant.NO);
            ClientVoiceBalanceVo hdUnlimitedFunction = functionOverlayService.getUnlimitedFunctionByCarFuncId(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
            if (Objects.nonNull(hdUnlimitedFunction)) {
                functionVo.setHdUnlimited(IsUnlimitedVoiceConstant.YES);
                functionVo.setHdUnlimitedExpireTime(hdUnlimitedFunction.getExpireTime());
            }
        }
        ClientVoiceBalanceVo generalVoiceBalanceVo = functionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
        if (Objects.nonNull(generalVoiceBalanceVo)) {
            Map<String, Long> generalMap = convertVoiceTimeUnits(generalVoiceBalanceVo.getVoiceTotalTime(), generalVoiceBalanceVo.getVoiceUsedTime(), generalVoiceBalanceVo.getVoiceBalance());;
            functionVo.setVoiceTotalTime(generalMap.get("voiceTotalTime"));
            functionVo.setVoiceUsedTime(generalMap.get("voiceUsedTime"));
            functionVo.setVoiceBalance(generalMap.get("voiceBalance"));
            functionVo.setUnlimited(IsUnlimitedVoiceConstant.NO);
            ClientVoiceBalanceVo unlimitedFunction = functionOverlayService.getUnlimitedFunctionByCarFuncId(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
            if (Objects.nonNull(unlimitedFunction)) {
                functionVo.setUnlimited(IsUnlimitedVoiceConstant.YES);
                functionVo.setUnlimitedExpireTime(unlimitedFunction.getExpireTime());
            }
        }
        longTimeChangeMB(functionVo);
        longTimeChangeNumber(functionVo);
        return functionVo;
    }

    @Override
    public void longTimeChangeNumber(ToClientFunctionVo functionVo) {
        if (Objects.nonNull(functionVo.getHdVoiceTotalTime())){
            functionVo.setHdVoiceTotalNumber(calculateNumber(functionVo.getHdVoiceTotalTime()));
        }
        if (Objects.nonNull(functionVo.getHdVoiceUsedTime())){
            functionVo.setHdVoiceUsedNumber(calculateNumber(functionVo.getHdVoiceUsedTime()));
        }
        if (Objects.nonNull(functionVo.getHdVoiceBalance())){
            functionVo.setHdVoiceBalanceNumber(calculateNumber(functionVo.getHdVoiceBalance()));
        }
        if (Objects.nonNull(functionVo.getVoiceTotalTime())){
            functionVo.setVoiceTotalNumber(calculateNumber(functionVo.getVoiceTotalTime()));
        }
        if (Objects.nonNull(functionVo.getVoiceUsedTime())){
            functionVo.setVoiceUsedNumber(calculateNumber(functionVo.getVoiceUsedTime()));
        }
        if (Objects.nonNull(functionVo.getVoiceBalance())){
            functionVo.setVoiceBalanceNumber(calculateNumber(functionVo.getVoiceBalance()));
        }
    }

    @Override
    public void longTimeChangeMB(ToClientFunctionVo functionVo) {
        if (Objects.nonNull(functionVo.getHdVoiceTotalTime())){
            functionVo.setHdVoiceTotalMB(calculateHdMB(functionVo.getHdVoiceTotalTime()));
        }
        if (Objects.nonNull(functionVo.getHdVoiceUsedTime())){
            functionVo.setHdVoiceUsedMB(calculateHdMB(functionVo.getHdVoiceUsedTime()));
        }
        if (Objects.nonNull(functionVo.getHdVoiceBalance())){
            functionVo.setHdVoiceBalanceMB(calculateHdMB(functionVo.getHdVoiceBalance()));
        }
        if (Objects.nonNull(functionVo.getVoiceTotalTime())){
            functionVo.setVoiceTotalMB(calculateMB(functionVo.getVoiceTotalTime()));
        }
        if (Objects.nonNull(functionVo.getVoiceUsedTime())){
            functionVo.setVoiceUsedMB(calculateMB(functionVo.getVoiceUsedTime()));
        }
        if (Objects.nonNull(functionVo.getVoiceBalance())){
            functionVo.setVoiceBalanceMB(calculateMB(functionVo.getVoiceBalance()));
        }
    }
    private Long calculateNumber(Long longTime) {
        BigDecimal decimal = new BigDecimal(longTime.toString());
        BigDecimal proportion = new BigDecimal("10");
        return decimal.multiply(proportion).longValue();
    }

    private BigDecimal calculateHdMB(Long hdLongTime) {
        BigDecimal decimal = new BigDecimal(hdLongTime.toString());
        BigDecimal proportion = new BigDecimal("0.385");
        return decimal.multiply(proportion).setScale(2,BigDecimal.ROUND_UP);
    }

    private BigDecimal calculateMB(Long longTime) {
        BigDecimal decimal = new BigDecimal(longTime.toString());
        BigDecimal proportion = new BigDecimal("0.125");
        return decimal.multiply(proportion).setScale(2,BigDecimal.ROUND_UP);
    }

    /**
     * 获取高清录音余额
     * @param carId 车辆id
     * @return ToClientFunctionVo
     */
    private ToClientFunctionVo getHDVoiceBalance(Long carId) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        ClientVoiceBalanceVo hdVoiceBalanceVo = functionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
        ToClientFunctionVo functionVo = BeanUtil.copyProperties(hdVoiceBalanceVo, ToClientFunctionVo.class);
        if (Objects.nonNull(hdVoiceBalanceVo)) {
            Map<String, Long> map = convertVoiceTimeUnits(hdVoiceBalanceVo.getVoiceTotalTime(), hdVoiceBalanceVo.getVoiceUsedTime(), hdVoiceBalanceVo.getVoiceBalance());
            functionVo.setHdVoiceTotalTime(map.get("voiceTotalTime"));
            functionVo.setHdVoiceUsedTime(map.get("voiceUsedTime"));
            functionVo.setHdVoiceBalance(map.get("voiceBalance"));
            longTimeChangeMB(functionVo);
            longTimeChangeNumber(functionVo);
            functionVo.setHdUnlimited(IsUnlimitedVoiceConstant.NO);
            ClientVoiceBalanceVo hdUnlimitedFunction = functionOverlayService.getUnlimitedFunctionByCarFuncId(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
            if (Objects.nonNull(hdUnlimitedFunction)) {
                functionVo.setHdUnlimited(IsUnlimitedVoiceConstant.YES);
                functionVo.setHdUnlimitedExpireTime(hdUnlimitedFunction.getExpireTime());
            }
        }
        return functionVo;
    }

    /**
     * 获取普通录音余额
     * @param carId 车辆id
     * @return ToClientFunctionVo
     */
    private ToClientFunctionVo getGeneralVoiceBalance(Long carId) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        ClientVoiceBalanceVo voiceBalanceVo = functionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
        ToClientFunctionVo functionVo = BeanUtil.copyProperties(voiceBalanceVo, ToClientFunctionVo.class);
        if (Objects.nonNull(functionVo)) {
            Map<String, Long> map = convertVoiceTimeUnits(functionVo.getVoiceTotalTime(), functionVo.getVoiceUsedTime(), functionVo.getVoiceBalance());
            functionVo.setVoiceTotalTime(map.get("voiceTotalTime"));
            functionVo.setVoiceUsedTime(map.get("voiceUsedTime"));
            functionVo.setVoiceBalance(map.get("voiceBalance"));
            longTimeChangeMB(functionVo);
            longTimeChangeNumber(functionVo);
            functionVo.setUnlimited(IsUnlimitedVoiceConstant.NO);
            ClientVoiceBalanceVo unlimitedFunction = functionOverlayService.getUnlimitedFunctionByCarFuncId(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
            if (Objects.nonNull(unlimitedFunction)) {
                functionVo.setUnlimited(IsUnlimitedVoiceConstant.YES);
                functionVo.setUnlimitedExpireTime(unlimitedFunction.getExpireTime());
            }
        }
        return functionVo;
    }

//    @Override
//    public List<ClientPackageVo> getPurchasedFencePackageByFuncCode(Long carId, String fenceFunction) {
//        return toClientFunctionDao.getPurchasedFencePackageByFuncCode(carId,fenceFunction);
//    }

    @Override
    public void bindCarAndFunction(ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId) {
        LambdaQueryWrapper<CarFunction> query = Wrappers.lambdaQuery(CarFunction.class)
                .eq(CarFunction::getCarId, carId);
        String funcCode = functionMapper.getFuncCodeById(functionRuleLog.getFuncId());
        String funcCodeList = "";
        CarFunction carFunction = carFunctionService.getOne(query);
        if (Objects.isNull(carFunction)) {
            funcCodeList = funcCode;
            carFunction = CarFunction.builder()
                    .carId(carId)
                    .funcCodeList(funcCodeList)
                    .build();
            carFunctionService.save(carFunction);
        } else {
            funcCodeList = carFunction.getFuncCodeList() + StrPool.COMMA + funcCode;
            LambdaUpdateWrapper<CarFunction> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(CarFunction::getFuncCodeList, funcCodeList);
            carFunctionService.update(carFunction, updateWrapper);
        }
        carFunctionService.updateFunctionCache(carId, funcCodeList);
    }

    @Override
    public void bindCarAndBaseFunction(Long carId, List<Long> functionIds, Long packId) {
//        for(Long functionId : functionIds){
//            String utcNowTime = DateTimeUtil.getUTCNowTime();
//            Date date = DateTimeUtil.StringToDateTime(utcNowTime);
//            ToClientCarFunction carFunction = carFunctionDao.selectByCarAndFunction(carId, functionId);
//            if (Objects.isNull(carFunction)) {
//                log.info("设备没有找到对应功能,carId={},funcId={}", carId, functionId);
//                return;
//            }
//            //开通基础服务
//            if (carFunction.getStatus().compareTo(FunctionStatusConstant.ENLIGHTEN_NOT) == 0){
//                carFunction.setStatus(FunctionStatusConstant.ENLIGHTEN);
//                carFunction.setUpdateTime(date);
//                carFunctionDao.update(carFunction);
//            }
//            //初始话普通录音和高清录音功能
//            ToClientFunctionDetail functionDetail = functionDetailDao.selectByDetailId(carFunction.getDetailId());
//            if (Objects.nonNull(functionDetail.getVoiceTotalTime()) && Objects.nonNull(functionDetail.getHdVoiceTotalTime())) {
//                if (functionDetail.getVoiceTotalTime() != 0) {
//                    functionDetail.setVoiceUsedTime(0L);
//                }
//                if (functionDetail.getHdVoiceUsedTime() != 0) {
//                    functionDetail.setHdVoiceUsedTime(0L);
//                }
//                functionDetail.setUpdateTime(date);
//                functionDetailDao.updateShip(functionDetail);
//            }
//        }
    }

    @Override
    public ToClientFunctionBalanceVo getVoiceBalanceV2(Long carId, Integer voiceQuality, Long userId) {
        ToClientFunctionBalanceVo functionBalanceVo = new ToClientFunctionBalanceVo();
        ToClientFunctionVo voiceBalance = getVoiceBalance(carId, voiceQuality, userId);
        BeanUtils.copyProperties(voiceBalance,functionBalanceVo);
        // 语音余量显示类型，0：M（默认），1：分钟，2：条数
        if (voiceBalance.getVoiceShowType().equals(0)){
            functionBalanceVo.setVoiceBalance(Objects.isNull(voiceBalance.getVoiceBalanceMB())?"0":String.valueOf(voiceBalance.getVoiceBalanceMB()));
            functionBalanceVo.setVoiceTotalTime(Objects.isNull(voiceBalance.getVoiceTotalMB())?"0":String.valueOf(voiceBalance.getVoiceTotalMB()));
            functionBalanceVo.setVoiceUsedTime(Objects.isNull(voiceBalance.getVoiceUsedMB())?"0":String.valueOf(voiceBalance.getVoiceUsedMB()));
            functionBalanceVo.setHdVoiceTotalTime(Objects.isNull(voiceBalance.getHdVoiceTotalMB())?"0":String.valueOf(voiceBalance.getHdVoiceTotalMB()));
            functionBalanceVo.setHdVoiceUsedTime(Objects.isNull(voiceBalance.getHdVoiceUsedMB())?"0":String.valueOf(voiceBalance.getHdVoiceUsedMB()));
            functionBalanceVo.setHdVoiceBalance(Objects.isNull(voiceBalance.getHdVoiceBalanceMB())?"0":String.valueOf(voiceBalance.getHdVoiceBalanceMB()));
        }
        if (voiceBalance.getVoiceShowType().equals(1)){
            functionBalanceVo.setVoiceBalance(Objects.isNull(voiceBalance.getVoiceBalance())?"0":String.valueOf(voiceBalance.getVoiceBalance()));
            functionBalanceVo.setVoiceTotalTime(Objects.isNull(voiceBalance.getVoiceTotalTime())?"0":String.valueOf(voiceBalance.getVoiceTotalTime()));
            functionBalanceVo.setVoiceUsedTime(Objects.isNull(voiceBalance.getVoiceUsedTime())?"0":String.valueOf(voiceBalance.getVoiceUsedTime()));
            functionBalanceVo.setHdVoiceTotalTime(Objects.isNull(voiceBalance.getHdVoiceTotalTime())?"0":String.valueOf(voiceBalance.getHdVoiceTotalTime()));
            functionBalanceVo.setHdVoiceUsedTime(Objects.isNull(voiceBalance.getHdVoiceUsedTime())?"0":String.valueOf(voiceBalance.getHdVoiceUsedTime()));
            functionBalanceVo.setHdVoiceBalance(Objects.isNull(voiceBalance.getHdVoiceBalance())?"0":String.valueOf(voiceBalance.getHdVoiceBalance()));
        }
        if (voiceBalance.getVoiceShowType().equals(2)){
            functionBalanceVo.setVoiceBalance(Objects.isNull(voiceBalance.getVoiceBalanceNumber())?"0":String.valueOf(voiceBalance.getVoiceBalanceNumber()));
            functionBalanceVo.setVoiceTotalTime(Objects.isNull(voiceBalance.getVoiceTotalNumber())?"0":String.valueOf(voiceBalance.getVoiceTotalNumber()));
            functionBalanceVo.setVoiceUsedTime(Objects.isNull(voiceBalance.getVoiceUsedNumber())?"0":String.valueOf(voiceBalance.getVoiceUsedNumber()));
            functionBalanceVo.setHdVoiceTotalTime(Objects.isNull(voiceBalance.getHdVoiceTotalNumber())?"0":String.valueOf(voiceBalance.getHdVoiceTotalNumber()));
            functionBalanceVo.setHdVoiceUsedTime(Objects.isNull(voiceBalance.getHdVoiceUsedNumber())?"0":String.valueOf(voiceBalance.getHdVoiceUsedNumber()));
            functionBalanceVo.setHdVoiceBalance(Objects.isNull(voiceBalance.getHdVoiceBalanceNumber())?"0":String.valueOf(voiceBalance.getHdVoiceBalanceNumber()));
        }
        return functionBalanceVo;
    }

    /**
     * 录音时长单位转换，ms转min
     * @param voiceTotalTime 录音总时长
     * @param voiceUsedTime  录音已用时长
     * @param voiceBalance   录音余额
     * @return Long
     */
    private static Map<String, Long> convertVoiceTimeUnits(Long voiceTotalTime, Long voiceUsedTime, Long voiceBalance) {
        Map<String, Long> result = new HashMap<>();
        if (Objects.nonNull(voiceTotalTime)) {
            result.put("voiceTotalTime", calcVoiceTime(voiceTotalTime));
        }
        if (Objects.nonNull(voiceUsedTime)) {
            result.put("voiceUsedTime", calcVoiceTime(voiceUsedTime));
        }
        if (Objects.nonNull(voiceBalance)) {
            result.put("voiceBalance", calcVoiceTime(voiceBalance));
        }
        return result;
    }

    /**
     * 录音时长单位转换，ms转min
     */
    private static Long calcVoiceTime(Long voiceTime) {
        if (Objects.isNull(voiceTime)) {
            return null;
        }
        BigDecimal voiceTimeDecimal = new BigDecimal(voiceTime);
        BigDecimal unitDecimal = new BigDecimal(60000L);
        voiceTime = voiceTimeDecimal.divide(unitDecimal, 0, BigDecimal.ROUND_HALF_UP).longValue();
        return voiceTime;
    }

    @Override
    public List<Long> selectAddedFunction() {
        LambdaQueryWrapper<Function> eq = Wrappers.lambdaQuery(Function.class)
                .eq(Function::getValueAdded, YseOrNoConstant.YES);
        List<Function> list = this.list(eq);
        List<Long> funcIds = list.stream().map(Function::getFuncId).collect(Collectors.toList());
        return funcIds;
    }

    @Override
    public String getFuncCodeById(Long funcId) {
        return functionMapper.getFuncCodeById(funcId);
    }

    @Override
    public List<String> getFuncCodeListByIds(List<Long> funcIdList) {
        return functionMapper.getFuncCodeListByIds(funcIdList);
    }

    @Override
    public List<Long> getFuncIdsByFuncCode(String funcCodeList) {
        return functionMapper.getFuncIdsByFuncCode(funcCodeList);
    }

    @Override
    public List<Function> getListByIds(List<Long> funcIdList) {
        return functionMapper.getListByIds(funcIdList);
    }

    @Override
    public Map<String, FunctionVo> getAvailableFuncByLogin(TokenUser tokenUser) {
        Map<String, FunctionVo> funMap = Maps.newHashMap();
        if(UserUtils.singleDevice(tokenUser)){
            // 单设备用户
            return getSingleDeviceFunction(tokenUser);
        }
        Long entId = tokenUser.getEntId();
        if (Objects.isNull(entId)){
            return funMap;
        }
        List<Long> carIds = saasCarVersionService.getCarIdsByEntId(entId);
        if (CollectionUtils.isEmpty(carIds)){
            return funMap;
        }
        List<String> deviceKeyList = carIds.stream().map(carId-> RedisUtil.getDeviceVersionKey(carId)).collect(Collectors.toList());
        List<List<String>> partition = ListUtil.partition(deviceKeyList, BatchLimitConstant.MAX_COUNT_500);
        Map<String /** 设备ID*/, Long /**版本ID*/> deviceIdVersionMap = Maps.newHashMap();
        partition.stream().forEach(partitionKey->{
            List<String> resultItem = redisUtils.mulGet(partitionKey);
            for (int i = 0; i < partitionKey.size(); i++) {
                String deviceId = partitionKey.get(i);
                String versionId = resultItem.get(i);
                if (StringUtils.isNotBlank(versionId)){
                    deviceIdVersionMap.put(deviceId, Long.valueOf(versionId));
                }
            }
        });
        if (MapUtils.isEmpty(deviceIdVersionMap)){
            return funMap;
        }
        List<String> versionKeyList = deviceIdVersionMap
                .values()
                .stream()
                .map(id->RedisUtil.getVersionKey(id))
                .collect(Collectors.toList());
        List<Long> functionIdList = Lists.newArrayList();
        for (String versionKey : versionKeyList) {
            Set<String> functionIdSet = redisService.members(versionKey);
            if (CollectionUtils.isNotEmpty(functionIdSet)){
                functionIdList.addAll(
                        functionIdSet.stream()
                                .map(functionId->Long.valueOf(functionId))
                                .collect(Collectors.toList())
                );
            }
        }
        List<Function> functionList = FunctionCacheJob.getFunctionByFuncIds(functionIdList);
        for (Function function : functionList) {
            FunctionVo functionVo = BeanUtil.copyProperties(function, FunctionVo.class);
            funMap.put(String.valueOf(function.getFuncId()), functionVo);
        }
        return funMap;
    }

    private Map<String, FunctionVo> getSingleDeviceFunction(TokenUser tokenUser) {
        Map<String, FunctionVo> funMap = Maps.newHashMap();
        Long userId = tokenUser.getUserId();
        String deviceVersionKey = RedisUtil.getDeviceVersionKey(userId);
        Object versionObj = redisUtils.get(deviceVersionKey);
        if (Objects.isNull(versionObj)){
            return funMap;
        }
        Long version = Long.valueOf(versionObj.toString());
        String versionKey = RedisUtil.getVersionKey(version);
        List<Long> functionIdList = Lists.newArrayList();
        Set<String> functionIdSet = redisService.members(versionKey);
        if (CollectionUtils.isNotEmpty(functionIdSet)){
            functionIdList.addAll(
                    functionIdSet.stream()
                            .map(functionId->Long.valueOf(functionId))
                            .collect(Collectors.toList())
            );
        }
        List<Function> functionList = FunctionCacheJob.getFunctionByFuncIds(functionIdList);
        for (Function function : functionList) {
            FunctionVo functionVo = BeanUtil.copyProperties(function, FunctionVo.class);
            funMap.put(String.valueOf(function.getFuncId()), functionVo);
        }
        return funMap;
    }

    @Override
    public Map<String, RemoteFunctionVo> getAvailableFuncByLoginFeign(TokenUser tokenUser){
        Map<String, FunctionVo> availableFuncByLogin = this.getAvailableFuncByLogin(tokenUser);
        if (MapUtils.isEmpty(availableFuncByLogin)){
            return Maps.newHashMap();
        }
        Map<String, RemoteFunctionVo> voMap = Maps.newHashMap();
        for (Map.Entry<String, FunctionVo> entry : availableFuncByLogin.entrySet()) {
            voMap.put(entry.getKey(), BeanUtil.copyProperties(entry.getValue(), RemoteFunctionVo.class));
        }
        return voMap;
    }

}
