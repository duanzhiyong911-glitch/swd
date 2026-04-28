package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteSaasVersionVo {
    @ApiModelProperty(value = "主键id")
    private Long versionId;
    @ApiModelProperty(value = "版本编号")
    private String versionNo;
    @ApiModelProperty(value = "版本名称")
    private String versionName;
    @ApiModelProperty(value = "版本类型")
    private Integer versionType;
    @ApiModelProperty(value = "版本内容")
    private String versionContent;
    @ApiModelProperty("是否上架：1.是 0.否")
    private Integer onSale;
    @ApiModelProperty("排序号")
    private Integer sort;
    @ApiModelProperty(value = "是否删除：1.是 0.否")
    private Integer deleted;
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}
