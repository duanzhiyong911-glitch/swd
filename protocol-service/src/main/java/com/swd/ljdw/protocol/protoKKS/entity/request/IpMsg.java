package com.swd.ljdw.protocol.protoKKS.entity.request;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;

import java.net.InetAddress;

/**
 * @author LSY
 * @since 2021/10/22
 */
public class IpMsg {

    private String imei;

    private InetAddress serverIp;

    private Integer serverPort;

    private Integer flowId;

    private PackageData packageData;

    public InetAddress getServerIp() {
        return serverIp;
    }

    public void setServerIp(InetAddress serverIp) {
        this.serverIp = serverIp;
    }

    public Integer getServerPort() {
        return serverPort;
    }

    public void setServerPort(Integer serverPort) {
        this.serverPort = serverPort;
    }

    public Integer getFlowId() {
        return flowId;
    }

    public void setFlowId(Integer flowId) {
        this.flowId = flowId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public PackageData getPackageData() {
        return packageData;
    }

    public void setPackageData(PackageData packageData) {
        this.packageData = packageData;
    }
}
