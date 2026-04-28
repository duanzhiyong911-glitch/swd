package com.swd.ljdw.api.pojo.location.statistics;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarStatisticsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "车辆信息")
    private CarDto carDto;

    private String location;

    private String dataDt;

}
