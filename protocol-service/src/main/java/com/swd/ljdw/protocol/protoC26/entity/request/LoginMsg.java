package com.swd.ljdw.protocol.protoC26.entity.request;

import com.swd.ljdw.protocol.protoC26.entity.PackageData;

public class LoginMsg {
    /**
     * 终端ID
     */
    private String imei;
    /**
     * 数据包
     */
    private PackageData packageData;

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

    @Override
    public String toString() {
        return "LoginMsg [imei=" + imei + ", packageData=" + packageData + "]";
    }
}
