package com.swd.ljdw.api.pojo.device;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
public class RemoteGetCarsByObjectTypeLimitDto {

    private List<Long> objectIds;
    private Integer objectType;
    private Boolean isActive;
    private Integer offset;
    private Integer pageSize;

    private List<Integer> machineTypes;
}
