package com.swd.ljdw.api.pojo.user.barcode;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteBarCodeQueryDto {

    private String imei;

    private String startTime;

    private String endTime;

    private String barCode;

    private Integer pageSize;

    private Integer pageNo;

}
