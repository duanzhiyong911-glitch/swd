package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import lombok.Data;

/***
 * 通用消息req
 */
@Data
public class CommomMsgReq extends CommonBaseReq {
    private Boolean readFlag;
    private Long carId;
    private String state;
}
