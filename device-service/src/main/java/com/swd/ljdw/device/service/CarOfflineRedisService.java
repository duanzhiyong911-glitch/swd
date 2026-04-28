package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;

import java.util.List;

/**
 * @author xJh
 * 基于Redis状态数据的离线车辆查询服务
 * @date 2025/8/9
 **/
public interface CarOfflineRedisService {
    /**
     * 离线车辆查询结果
     */
    class OfflineCarResult {
        private final List<CarSta> cars;
        private final Integer totalCount;

        public OfflineCarResult(List<CarSta> cars, Integer totalCount) {
            this.cars = cars;
            this.totalCount = totalCount;
        }

        public List<CarSta> getCars() {
            return cars;
        }

        public Integer getTotalCount() {
            return totalCount;
        }
    }

    /**
     * 基于Redis状态数据查询离线车辆总数
     *
     * @param offlineCarVo 查询条件
     * @return 离线车辆总数
     */
    Integer queryOfflineCarPageCountFromRedis(OfflineCarVo offlineCarVo);



    /**
     * 基于Redis状态数据查询离线车辆（总数+分页结果）
     *
     * @param offlineCarVo 查询条件
     * @return 包含总数和分页结果的对象
     */
    OfflineCarResult queryOfflineCarWithTotalFromRedis(OfflineCarVo offlineCarVo, Boolean export);

    /**
     * 关闭线程池资源
     * 应用关闭时调用，释放资源
     */
    void shutdown();
}
