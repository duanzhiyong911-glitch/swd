package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:36
 */
public interface FunctionMapper extends BaseMapper<Function> {

    String getFuncCodeById(@Param("funcId") Long funcId);

    List<String> getFuncCodeListByIds(@Param("funcIdList") List<Long> funcIdList);

    List<Long> getFuncIdsByFuncCode(@Param("funcCodeList") String funcCodeList);

    List<Function> getListByFuncCode(@Param("funcCodeList") String funcCodeList);

    List<Function> getListByIds(@Param("funcIdList") List<Long> funcIdList);

    List<Function> getAllFun();

    List<Function> getBClientFun(@Param("buzType")Integer buzType);

}
