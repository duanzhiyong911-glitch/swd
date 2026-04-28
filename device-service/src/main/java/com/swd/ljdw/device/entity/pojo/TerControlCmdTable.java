package com.swd.ljdw.device.entity.pojo;


import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
* 
* @TableName tercontrolcmd
*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName("tercontrolcmd")
public class TerControlCmdTable implements Serializable {

    /**
    * 设备类型id
    */
    @ApiModelProperty("设备类型id")
    private Long machineTypeId;
    /**
    * 设备名称
    */
    @ApiModelProperty("设备名称")
    private String machineName;
    /**
    * 恢复油电指令
    */
    @ApiModelProperty("恢复油电指令")
    private String supplyOilCmd;
    /**
    * 断油电指令
    */
    @ApiModelProperty("断油电指令")
    private String stopOilCmd;
    /**
    * 是否生效（0.不生效  1.生效）
    */
    @ApiModelProperty("是否生效（0.不生效  1.生效）")
    private Integer isAble;

}
