package com.swd.ljdw.device.entity.dto.mid;

import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/6/18
 */
@Data
public class SaleBatchDto {
    private List<String> exist;
    private List<CarChangeInfoDto> success;
}
