package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import lombok.Data;

import java.util.List;

/**
 * 车辆分组
 * @author Leon
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupFind {

    /** 全部直属车辆 */
    private List<TreeCarFind> allCars;
    /** 在线直属车辆 */
    private List<TreeCarFind> onlineCars;
    /** 离线直属车辆 */
    private List<TreeCarFind> offlineCars;

    /** 总数 */
    private Integer allCount = 0;
    /** 在线数量 */
    private Integer onlineCount = 0;
    /** 离线数量 */
    private Integer offlineCount = 0;



}
