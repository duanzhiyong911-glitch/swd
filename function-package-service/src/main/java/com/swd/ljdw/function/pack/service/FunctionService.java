package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.pojo.function.*;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author Eric
 * @Since 2022/11/16 11:11
 */
public interface FunctionService extends IService<Function> {


    Map<String, FunctionVo> getAvailableFunction(Long carId);

//    ToClientFunctionVo getPointIntervalByFuncCode(Long carId,String funcCode);

    /**
     * 获取轨迹可查范围
     * @param carId 设备id
     * @return ClientTrackRangeVo
     */
    ClientTrackRangeVo getTrackUsedDay(Long carId);

    ClientVoiceRangeVo getVoiceUsedDay(Long carId);

    ToClientFunctionVo getVoiceBalance(Long carId, Integer voiceQuality, Long bisUserId);

//    List<ClientPackageVo> getPurchasedFencePackageByFuncCode(Long carId, String fenceFunction);

    void longTimeChangeNumber(ToClientFunctionVo functionVo);

    void longTimeChangeMB(ToClientFunctionVo functionVo);

    void bindCarAndFunction(ClientOrderPackageFunctionRuleLog functionRuleLog, Long carId);

    void bindCarAndBaseFunction(Long carId, List<Long> functionIds, Long packId);

    ToClientFunctionBalanceVo getVoiceBalanceV2(Long carId, Integer voiceQuality, Long userId);

    /**
     * 获取所有的增值功能项
     * @return
     */
    List<Long> selectAddedFunction();

    String getFuncCodeById(Long funcId);

    List<String> getFuncCodeListByIds(List<Long> funcIdList);

    List<Long> getFuncIdsByFuncCode(String funcCodeList);

    List<Function> getListByIds(List<Long> funcIdList);

    Map<String, FunctionVo> getAvailableFuncByLogin(TokenUser tokenUser);

    Map<String, RemoteFunctionVo> getAvailableFuncByLoginFeign(TokenUser tokenUser);
}
