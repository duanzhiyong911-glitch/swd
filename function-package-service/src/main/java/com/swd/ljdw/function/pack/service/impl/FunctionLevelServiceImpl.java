package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.mapper.core.ClientFunctionLevelMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;
import com.swd.ljdw.function.pack.service.FunctionLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @ClassName ClientFunctionLevelServiceImpl
 * @Author wuyz
 * @Date 2023/4/10 15:06
 **/
@Service
public class FunctionLevelServiceImpl extends ServiceImpl<ClientFunctionLevelMapper, ClientFunctionLevel> implements FunctionLevelService {

    @Autowired
    private ClientFunctionLevelMapper clientFunctionLevelMapper;

    @Override
    public List<ClientFunctionLevel> getFuncParamByFuncCode(Long carId, Long funcId, String time) {
        return clientFunctionLevelMapper.getFuncParamByFuncCode(carId, funcId, time);
    }

    @Override
    public List<ClientFunctionLevel> getAllAvailableLevel(Long carId, Long funcId) {
        Date utc = DateTimeUtil.getUTCDate();
        return clientFunctionLevelMapper.getAllAvailableLevel(utc, carId, funcId);
    }

    @Override
    public void batchInsert(Long carId, Long funcId, List<ClientFunctionLevel> levels) {
        clientFunctionLevelMapper.batchInsert(carId, funcId, levels);
    }

    @Override
    public void updateExpTime(Long id, Date expTime) {
        LambdaUpdateWrapper<ClientFunctionLevel> update = Wrappers.lambdaUpdate(ClientFunctionLevel.class)
                .set(ClientFunctionLevel::getExpireTime, expTime)
                .eq(ClientFunctionLevel::getId, id);
        this.update(null, update);
    }

}
