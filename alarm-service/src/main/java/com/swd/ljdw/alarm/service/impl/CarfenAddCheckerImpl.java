//package com.swd.ljdw.alarm.service.impl;
//
//import cn.hutool.core.bean.BeanUtil;
//import com.google.common.collect.Maps;
//import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
//import com.swd.ljdw.alarm.feign.SassFunctionFeignService;
//import com.swd.ljdw.alarm.service.SassFunctionService;
//import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
//import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
//import com.swd.ljdw.base.core.exception.BaseException;
//import com.swd.ljdw.base.core.service.FunctionVersionChecker;
//import com.swd.ljdw.commons.enums.DetailedErrorType;
//import com.swd.ljdw.commons.pojo.SassFunction;
//import com.swd.ljdw.commons.pojo.TokenUser;
//import org.aspectj.lang.JoinPoint;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//
//@Service
//public class CarfenAddCheckerImpl implements FunctionVersionChecker {
//
//    Map<Integer, Long> typeFunctionIdMap = Maps.newHashMap();
//
//    public CarfenAddCheckerImpl(){
//        super();
//        checkers.put("/carFence/add", this);
//        typeFunctionIdMap.put(0, 1002L);
//        typeFunctionIdMap.put(1, 1003L);
//        typeFunctionIdMap.put(2, 1004L);
//    }
//
//    @Autowired
//    private SassFunctionFeignService sassFunctionFeignService;
//
//    @Autowired
//    private SassFunctionService sassFunctionService;
//
//    @Override
//    public void check(JoinPoint joinPoint , TokenUser user, FunctionVersionCheck versionCheck, String uri) {
//        // 当前登录用户所在组织拥有的功能列表
//        Map<String, RemoteFunctionVo> myFunctionVoMap = sassFunctionFeignService.getAvailableFuncByLoginFeign(user);
//        List<SassFunction> functionConfigList = sassFunctionService.getFunctionConfig(uri);
//        Long myMaxFunctionId = 0L;
//        for (SassFunction sassFunction : functionConfigList) {
//            RemoteFunctionVo remoteFunctionVo = myFunctionVoMap.get(String.valueOf(sassFunction.getFuncId()));
//            if (Objects.nonNull(remoteFunctionVo) && remoteFunctionVo.getFuncId() > myMaxFunctionId){
//                myMaxFunctionId = remoteFunctionVo.getFuncId();
//            }
//        }
//        if (myMaxFunctionId <= 0L){
//            throw new BaseException("40003", "403", "版本校验不通过", null);
//        }
//        Object[] args = joinPoint.getArgs();
//        CarFenceEditDto editDto = null;
//        for (int i = 0; i < args.length; i++) {
//            if (args[i] instanceof CarFenceEditDto){
//                editDto = BeanUtil.copyProperties(args[i], CarFenceEditDto.class);
//                break;
//            }
//        }
//        if (Objects.isNull(editDto)||Objects.isNull(editDto.getType())){
//            throw new BaseException(DetailedErrorType.NO_FUNCTION_PERMISSION);
//        }
//        Long operFunctionId = typeFunctionIdMap.get(editDto.getType());
//        if (myMaxFunctionId >= operFunctionId){
//
//        } else {
//            throw new BaseException("40003", "403", "版本校验不通过", null);
//        }
//
//    }
//}
