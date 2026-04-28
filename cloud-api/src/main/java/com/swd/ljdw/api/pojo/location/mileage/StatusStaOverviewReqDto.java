package com.swd.ljdw.api.pojo.location.mileage;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.Data;

import java.util.List;

/**
 * 运行统计总览
 *
 * @author Leon
 * 2017年10月29日 下午4:15:11
 */
@Data
public class StatusStaOverviewReqDto {
    private List<CarDto> cars;
    private String startTime;
    private String endTime;
    private Long diffDays;
    private TokenUser user;

}
