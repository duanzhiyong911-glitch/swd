package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Data
public class CarAllocate {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long allocateId;
    private Integer allocateCount;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long operateDeptId;
    private String operateDeptName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long operateEmployeeId;
    private String operateEmployeeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long targetDeptId;
    private String targetDeptName;
    private String createTime;
    private List<CarChangeInfoDto> cars;
}
