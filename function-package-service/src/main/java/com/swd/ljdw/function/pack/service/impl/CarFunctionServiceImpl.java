package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.function.pack.entity.dto.mq.CarLifeCycleEventDto;
import com.swd.ljdw.function.pack.entity.pojo.ToClientCarFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientCarFunctionDto;
import com.swd.ljdw.function.pack.mapper.core.CarFunctionMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.service.CarFunctionService;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName ClientCarFunctionServiceImpl
 * @Author wuyz
 * @Date 2023/4/6 16:05
 **/
@Service
public class CarFunctionServiceImpl extends ServiceImpl<CarFunctionMapper, CarFunction> implements CarFunctionService {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private CarFunctionMapper carFunctionMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private FunctionService functionService;

    @Override
    public CarFunction getByCarId(Long carId) {
        LambdaQueryWrapper<CarFunction> query = Wrappers.lambdaQuery(CarFunction.class)
                .eq(CarFunction::getCarId, carId);
        return carFunctionMapper.selectOne(query);
    }

    @Override
    public List<CarFunction> getByCarIds(List<Long> carIds) {
        LambdaQueryWrapper<CarFunction> query = Wrappers.lambdaQuery(CarFunction.class)
                .in(CarFunction::getCarId, carIds);
        return carFunctionMapper.selectList(query);
    }

    @Override
    public void setFunctionCache(CarLifeCycleEventDto carLifeCycleEvent) {
        Long carId = carLifeCycleEvent.getCarId();
        List<CarFunction> functionByCarIds = getByCarIds(Collections.singletonList(carId));
        Object[] array = functionByCarIds.stream()
                .findFirst()
                .map(CarFunction::getFuncCodeList)
                .map(funcId -> funcId.split(StrUtil.COMMA))
                .orElse(null);
        if (Objects.isNull(array)) {
            return;
        }
        redisUtils.sSet(RedisConstant.getCarFuncKey(carId), array);
    }

    @Override
    public void clearFunctionCache(CarLifeCycleEventDto carLifeCycleEvent) {
        redisUtils.del(RedisConstant.getCarFuncKey(carLifeCycleEvent.getCarId()));
    }

    @SuppressWarnings("unchecked")
    @Override
    public void updateFunctionCache(Long carId, String funcCodeList) {
        if (Objects.isNull(carId) || StrUtil.isBlank(funcCodeList)) {
            return;
        }
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> valueSerializer = (RedisSerializer<String>) redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            String carFuncKey = RedisConstant.getCarFuncKey(carId);
            String[] split = funcCodeList.split(StrPool.COMMA);
            byte[][] ret = new byte[split.length][];
            for (int i = 0; i < ret.length; i++) {
                ret[i] = valueSerializer.serialize(split[i]);
            }
            byte[] keyByteArr = keySerializer.serialize(carFuncKey);
            connection.del(keyByteArr);
            connection.sAdd(keyByteArr, ret);
            return null;
        });
    }

    @Override
    public ClientCarFunctionDto selectUnionServerTime(Long deviceId, Long funcId){
        return carFunctionMapper.selectUnionServerTime(deviceId, funcId);
    }

    @Override
    public CarFunction getCarFunctionByCarIdAndFuncId(Long id, Long funcId) {
        String funcCode = functionService.getFuncCodeById(funcId);
        LambdaQueryWrapper<CarFunction> query = Wrappers.lambdaQuery(CarFunction.class)
                .eq(CarFunction::getCarId, id)
                .like(CarFunction::getFuncCodeList, funcCode);
        CarFunction carFunction = carFunctionMapper.selectOne(query);
        return carFunction;
    }

}
