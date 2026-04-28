package com.swd.ljdw.device.entity.pojo;

import com.swd.ljdw.device.entity.dto.CarDto;
import lombok.Data;

import java.util.List;

@Data
public class CarStatusGroup {
    /** 总数 */
    private Integer allCount = 0;
    /** 在线数量 */
    private Integer onlineCount = 0;
    /** 离线数量 */
    private Integer offlineCount = 0;
    /** 未激活数量 */
    private Integer unActiveCount = 0;

    private List<CarDto> cars;

}
