package com.swd.ljdw.device.service;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.mq.MQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 数据清洗：同步car表用户到期时间到car_join
 * @author 20438
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarJoinDataCleanService {

    private final CarDao carDao;
    private final MQProducer mQProducer;

    /**
     * 遍历tcar，按页将customExpireTime推送到car_join同步MQ
     *
     * @param pageSize 单次分页条数
     * @return 实际推送条数
     */
    public int cleanCarJoinCustomExpireTime(int pageSize) {
        int pageIndex = 1;
        int updated = 0;
        while (true) {
            int rowIndex = pageSize * (pageIndex - 1);
            List<Car> carList = carDao.queryPage(rowIndex, pageSize);
            if (CollectionUtils.isEmpty(carList)) {
                break;
            }
            log.info("car_join数据清洗，当前批次 {}，size={}", pageIndex, carList.size());
            for (Car car : carList) {
                try {
                    saveCarJoin(car, car.getCustomExpireTime());
                    updated++;
                } catch (Exception ex) {
                    log.error("car_join数据清洗失败, carId={}", car.getCarId(), ex);
                }
            }
            pageIndex++;
        }
        log.info("car_join数据清洗完成，推送数量={}", updated);
        return updated;
    }

    private void saveCarJoin(Car car, String customExpireTime) {
        SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
        List<CarJoin> carJoinArrayList = Lists.newArrayList();
        CarJoin carJoin = new CarJoin();
        carJoin.setCarId(car.getCarId());
        carJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(customExpireTime));
        carJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(car.getUpdateTime()));
        carJoinArrayList.add(carJoin);
        syncCarJoinMsg.setUpdateList(carJoinArrayList);
        mQProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
    }
}

