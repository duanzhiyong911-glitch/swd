package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteProcessLabelLinkStatusDto {

    private Long userId;
    private Integer userType;
    private String imei;
    private List<String> tagIdList;

}
