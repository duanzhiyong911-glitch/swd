package com.swd.ljdw.location.entity.dto.comsumer;

import com.swd.ljdw.location.entity.dto.position.Point;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class AddressParseDto {
    private String imei;
    private Point point;
    private String requestId;
    private Integer requestType;
    private String params;
    private Integer remoteType;
    private Integer status;
    private Date requestTime;
    private String remark;
}
