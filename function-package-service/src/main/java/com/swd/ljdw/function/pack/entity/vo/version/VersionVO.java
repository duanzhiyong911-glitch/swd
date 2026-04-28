package com.swd.ljdw.function.pack.entity.vo.version;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.function.pack.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigDetailVO;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigQueryListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本返参")
public class VersionVO {

    @ApiModelProperty(value = "主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty(value = "版本编号")
    private String versionNo;

    @ApiModelProperty(value = "版本名称")
    private String versionName;

    @ApiModelProperty(value = "版本类型：1.免费使用 2.付费购买")
    private Integer versionType;

    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @ApiModelProperty("是否上架：1.是 0.否")
    private Integer onSale;

    @ApiModelProperty("排序号")
    private Integer sort;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @ApiModelProperty(value = "版本周期返参列表")
    private List<VersionPeriodVO> periodVOList;

    @ApiModelProperty(value = "功能id列表")
    private List<Long> funcIdList;

    @ApiModelProperty(value = "代理配置信息")
    private VersionAgentConfigQueryListVO agentConfigVO;

    @ApiModelProperty(value = "代理配置详情列表")
    private List<VersionAgentConfigDetailVO> agentConfigDetailVOList;

    @ApiModelProperty(value = "版本设备类型关联列表")
    private List<VersionMachineTypeVO> versionMachineTypeVOList;
}