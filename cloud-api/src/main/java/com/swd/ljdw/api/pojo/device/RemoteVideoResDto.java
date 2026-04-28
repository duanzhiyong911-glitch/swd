package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteVideoResDto {
    /**
     * 指令流水号
     */
    private String SerialNo;
    /** 设备imei **/
    private String imei;
    /** 设备流水号 **/
    private Integer machineSerialNo;
    /** 音视频资源总数 */
    private Integer resourceTotal;
    /** 音视频资源列表 */
    private List<RemoteVideoResourceResDto> videoResourceLists;
    /** 数据包序号 */
    private Integer serialNum;
    /** 数据包总数 */
    private Integer totalPackage;
    /** 数据包 */
    private byte[] dataContent;

}
