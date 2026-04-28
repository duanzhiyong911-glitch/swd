package com.swd.ljdw.function.pack.entity.pojo.instruction;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description C端APP-搜索和查询指令记录  入参
 * @Author ldy
 * @Since 2022/11/23 14:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientOrderLogReqDto {



    @ApiModelProperty(value = "发送类型（0在线指令；1离线指令）")
    private Integer sendType;


    @ApiModelProperty(value = "0：发送失败 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答")
    private List<Integer> stateList;


    @ApiModelProperty(value = "指令类型 （0查询指令；1设置指令；2控制指令）")
    private List<Integer>  orderTypeList;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei，machineName，carNO模糊查询")
    private String search;


    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;


    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;


    @ApiModelProperty(value = "开始时间")
    private String startDate;


    @ApiModelProperty(value = "结束时间")
    private String endDate;

    private Integer offset;

    @ApiModelProperty(value = "客户端语言")
    private String lang;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;
}
