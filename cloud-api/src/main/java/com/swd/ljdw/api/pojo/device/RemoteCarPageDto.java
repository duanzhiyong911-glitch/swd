package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.location.third.CarDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteCarPageDto {

    private List<CarDto> carDtoList;

    private Integer total;


}
