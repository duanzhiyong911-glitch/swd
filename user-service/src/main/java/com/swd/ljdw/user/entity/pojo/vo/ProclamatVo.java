package com.swd.ljdw.user.entity.pojo.vo;

import com.swd.ljdw.user.entity.pojo.Proclamat;

import java.util.List;

public class ProclamatVo {
    private Proclamat proclamat;

    private List<Long> userIds;

    public Proclamat getProclamat() {
        return proclamat;
    }

    public void setProclamat(Proclamat proclamat) {
        this.proclamat = proclamat;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }
}
