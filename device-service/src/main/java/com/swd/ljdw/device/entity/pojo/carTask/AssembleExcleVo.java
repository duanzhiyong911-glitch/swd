package com.swd.ljdw.device.entity.pojo.carTask;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author zzc
 * @Date: 2021/9/27 16:06
 * @description: 自定义导出excel所需参数
 */
@Data
public class AssembleExcleVo {

    private boolean isGroupName;     //导出字段是否包含【分组名称】
    private boolean isCarState;      //导出字段是否包含【车辆状态】
    private boolean isIccidState;    //导出字段是否包含【卡状态】
    private boolean isMachineType;   //导出字段是否包含【设备类型】
    private boolean isStaOverview;    //导出字段是否包含【运行总览】类信息
    private boolean isStaFuel;    //导出字段是否包含【油量统计】类信息
    private boolean isStaDriving;    //导出字段是否包含【驾驶行为】类信息
    private Map<Integer, String> machineTypeMap; //设备类型映射集合
    private List<String> baseInfoParams; //基础字段
    private List<Long> baseParamIds; // 基础字段对应键
    private List<String> titleSet;    // 导出字段
}
