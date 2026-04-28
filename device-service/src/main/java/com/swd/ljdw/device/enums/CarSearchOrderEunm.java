package com.swd.ljdw.device.enums;

public enum CarSearchOrderEunm {
    DayMileage("dayMileage", "今日里程"),
    ServiceTime("serviceTime", "用户到期"),
    PlatformTime("platformTime", "平台到期"),
    JoinTime("joinTime", "导入时间"),
    SaleTime("saleTime",  "销售时间"),
    ActiveTime("activeTime", "激活时间");
    private String label;
    private String name;

    CarSearchOrderEunm(String label, String name) {
        this.label = label;
        this.name = name;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
