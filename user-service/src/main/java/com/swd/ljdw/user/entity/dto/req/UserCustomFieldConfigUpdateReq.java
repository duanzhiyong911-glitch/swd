package com.swd.ljdw.user.entity.dto.req;

import lombok.Data;

/**
 * @author lrk
 * @date 2025/12/12
 */
@Data
public class UserCustomFieldConfigUpdateReq {

    private Integer moduleType;

    private Integer title;

    private Integer subTitle;

    private Integer bottomContent;

    private String sensor;

    private String openSensor;

    private  Integer configType;

}
