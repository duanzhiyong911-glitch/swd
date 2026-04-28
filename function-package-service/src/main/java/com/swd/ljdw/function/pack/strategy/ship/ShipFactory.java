package com.swd.ljdw.function.pack.strategy.ship;

import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.constant.PackageCategoryConstant;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;

/**
 * @ClassName ShipFactory
 * @Author wuyz
 * @Date 2022/11/25 15:36
 **/
@Component
public class ShipFactory {

    @Autowired
    private LevelFunctionShip levelPackageShip;

    @Autowired
    private OverlayFunctionShip overlayPackageShip;

    @Autowired
    private ServiceFunctionShip servicePackageShip;

    @Autowired
    private ActiveFunctionShip activeFunctionShip;

    @Autowired
    private ServiceLongShip serviceLongShip;

    @Autowired
    private DataRecoveryFunctionShip dataRecoveryFunctionShip;

    @Autowired
    private AddPackageShip addPackageShip;


    private static HashMap<Integer, Ship> ships = new HashMap<>();

    private static HashMap<Long, Integer> functions = new HashMap<>();

    @PostConstruct
    private void buildMap() {
        ships.put(PackageCategoryConstant.SERVICE,servicePackageShip);
        ships.put(PackageCategoryConstant.LEVEL,levelPackageShip);
        ships.put(PackageCategoryConstant.OVERLAY,overlayPackageShip);
        ships.put(PackageCategoryConstant.ACTIVE,activeFunctionShip);
        ships.put(PackageCategoryConstant.DATA_RECOVERY,dataRecoveryFunctionShip);
        ships.put(PackageCategoryConstant.SERVICE_LONG,serviceLongShip);
        ships.put(PackageCategoryConstant.ADD,addPackageShip);


        functions.put(FunctionIdConstant.func_location_duration,PackageCategoryConstant.LEVEL);
        functions.put(FunctionIdConstant.func_track_range,PackageCategoryConstant.LEVEL);
        functions.put(FunctionIdConstant.func_voice_balance,PackageCategoryConstant.OVERLAY);
        functions.put(FunctionIdConstant.func_voice_hd_balance,PackageCategoryConstant.OVERLAY);
        functions.put(FunctionIdConstant.func_package_active,PackageCategoryConstant.ACTIVE);
        functions.put(FunctionIdConstant.func_package_activeLong,PackageCategoryConstant.SERVICE);
        functions.put(FunctionIdConstant.phone_service_relate,PackageCategoryConstant.SERVICE_LONG);
        functions.put(FunctionIdConstant.phone_service_addFriends_count,PackageCategoryConstant.ADD);
        functions.put(FunctionIdConstant.func_voice_range,PackageCategoryConstant.LEVEL);
        functions.put(FunctionIdConstant.func_voice_recovery,PackageCategoryConstant.DATA_RECOVERY);
    }


    public static Ship getShip(ClientOrderPackageFunctionRuleLog rule){
        Integer category = functions.get(rule.getFuncId());
        return ships.get(category);
    }

    public static Integer getCategory(Long funcId){
        return functions.get(funcId);
    }
}
