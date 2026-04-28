package com.swd.ljdw.function.pack.entity.po;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.annotation.*;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本")
@TableName(value = "t_saas_version")
public class Version {

    @TableId(value = "version_id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private Long versionId;

    @TableField(value = "version_no")
    @ApiModelProperty(value = "版本编号")
    private String versionNo;

    @TableField(value = "version_name")
    @ApiModelProperty(value = "版本名称")
    private String versionName;

    @TableField(value = "version_type")
    @ApiModelProperty(value = "版本类型, 1:免费使用  2:付费购买")
    private Integer versionType;

    @TableField(value = "version_content")
    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @TableField(value = "on_sale")
    @ApiModelProperty("是否上架：1.是 0.否")
    private Integer onSale;

    @TableField(value = "sort")
    @ApiModelProperty("排序号")
    private Integer sort;

    @TableField(value = "deleted")
    @TableLogic
    @ApiModelProperty(value = "是否删除：1.是 0.否")
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public void init() {
        setVersionNo(randomVersionNo());
        // 版本默认下架
        setOnSale(YesOrNoConstant.NO);
        setSort(0);
    }

    private String randomVersionNo() {
        return "V" + IdUtil.fastSimpleUUID().substring(0, 30);
    }

}