package com.swd.ljdw.user.entity.vo;

import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author 20438
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomAppVO extends CustomApp {

    @ApiModelProperty("企业名称")
    private String entName;
}