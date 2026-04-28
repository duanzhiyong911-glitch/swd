package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.util.List;

@Data
public class RemoteQueryBySubFlagAndNameAndImeiDto {

    private Long entId;
    private String searchContent;
    private Integer pageSize;
    private Integer pageIndex;
    private Integer subFlag;
    private String parentLink;
}
