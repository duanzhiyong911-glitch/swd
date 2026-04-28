//package com.swd.ljdw.function.pack.strategy.validation;
//
//import com.swd.ljdw.function.pack.constant.FunctionValidTypeConstant;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import java.util.HashMap;
//
///**
// * @Description 校验工厂
// * @Author ZCone
// * @Since 2023/4/24 16:56
// */
//@Component
//public class FunctionValidFactory {
//
//    @Autowired
//    private ServiceActiveFunctionValid serviceActiveFunctionValid;
//
//    @Autowired
//    private ServiceTimeFunctionValid serviceTimeFunctionValid;
//
//    @Autowired
//    private OverlayFunctionValid overlayFunctionValid;
//
//    @Autowired
//    private LevelFunctionValid levelFunctionValid;
//
//    private static final HashMap<Integer, FunctionValid> VALID_HASH_MAP = new HashMap<>();
//
//    @PostConstruct
//    private void initFunctionValid() {
//        VALID_HASH_MAP.put(FunctionValidTypeConstant.SERVICE_ACTIVE, serviceActiveFunctionValid);
//        VALID_HASH_MAP.put(FunctionValidTypeConstant.SERVICE_TIME, serviceTimeFunctionValid);
//        VALID_HASH_MAP.put(FunctionValidTypeConstant.OVERLAY, overlayFunctionValid);
//        VALID_HASH_MAP.put(FunctionValidTypeConstant.LEVEL, levelFunctionValid);
//    }
//
//    public static FunctionValid getFunctionValid(Integer functionValidType) {
//        return VALID_HASH_MAP.get(functionValidType);
//    }
//
//}
