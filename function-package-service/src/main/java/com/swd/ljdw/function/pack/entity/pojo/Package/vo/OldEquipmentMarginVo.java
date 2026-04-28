package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yanzu
 * @description 旧设备余量
 * @create 2023-08-24 15:26
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OldEquipmentMarginVo {

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    @ApiModelProperty(value = "功能项")
    private String funcName;

    @ApiModelProperty(value = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validTime;

    @ApiModelProperty(value = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    @ApiModelProperty(value = "剩余余量")
    private String allowance;

}
