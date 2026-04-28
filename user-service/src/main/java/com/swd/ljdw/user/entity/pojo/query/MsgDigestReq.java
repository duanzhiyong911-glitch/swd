package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

public class MsgDigestReq extends CommonBaseReq {

    @ApiModelProperty("详细id")
    private String detailId;

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("MsgDigestReq{");
        sb.append("detailId='").append(detailId).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
