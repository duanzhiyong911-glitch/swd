package com.swd.ljdw.api.pojo.device.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description S722L拓展字段
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS722LPositionExDataView {

    /** 电量 **/
    private String power;


    private String voltage;

}
