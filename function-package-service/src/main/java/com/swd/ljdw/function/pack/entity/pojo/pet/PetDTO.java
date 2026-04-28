package com.swd.ljdw.function.pack.entity.pojo.pet;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : icxx
 * @since 2023-08-23
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PetDTO", description="")
public class PetDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键id
     */
    @ApiModelProperty(value = "主键id")
    private Long id;

    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /**
     * 宠物名称
     */
    @ApiModelProperty(value = "宠物名称")
    private String name;

    /**
     * 宠物年龄
     */
    @ApiModelProperty(value = "宠物年龄")
    private String age;

    /**
     * 宠物体重
     */
    @ApiModelProperty(value = "宠物体重")
    private String weight;

    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话")
    private String phone;

    /**
     * 宠物类型
     */
    @ApiModelProperty(value = "宠物类型")
    private String type;

    /**
     * 图片路径
     */
    @ApiModelProperty(value = "图片路径")
    private String imageUrl;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;




}
