package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.user.constant.EntAuthConfigItemConstant;
import lombok.Data;

import java.util.Date;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:02
 * @see EntAuthConfigItemConstant
 */
@Data
public class EntAuthConfig {
    private Long id;

    private Long entId;

    private String configItem;

    private Boolean isChild;

    private String remark;

    private Date createTime;

    private Date updateTime;
}
