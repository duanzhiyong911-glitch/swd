package com.swd.ljdw.api.pojo.device;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
public class RemoteQueryByObjectTypeAndNameAndImeiDto {

    private List<Long> objectIds;
    private Integer objectType;
    private String searchContent;
    private Integer pageSize;
    private Integer pageIndex;
}
