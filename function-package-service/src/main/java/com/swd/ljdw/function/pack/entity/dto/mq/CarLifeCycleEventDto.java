package com.swd.ljdw.function.pack.entity.dto.mq;

import com.swd.ljdw.commons.constant.CarLifeCycleEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/12/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarLifeCycleEventDto {
    /** 事件类型 */
    private String type;
    /** 设备id */
    private Long carId;
    /** 事件发生时间(UTC) */
    private String occurTime;

    public CarLifeCycleEventDto(CarLifeCycleEvent event, Long carId, String occurTime) {
        this.type = event.getEvent();
        this.carId = carId;
        this.occurTime = occurTime;
    }
}
