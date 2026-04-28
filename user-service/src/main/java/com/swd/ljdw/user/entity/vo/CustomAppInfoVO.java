package com.swd.ljdw.user.entity.vo;

import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author 20438
 */
@Data
@ApiModel("定制应用详单VO")
public class CustomAppInfoVO {
    private CustomAppVO customApp;
    private List<CustomAppSsl> customAppSslList;
}


