package com.swd.ljdw.pay.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 测试支付表
 * @author ivanhuang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "测试支付表", description = "")
@TableName("t_test_pay")
public class TestPay {

    @ApiModelProperty(value = "测试支付标识")
    @TableId(value = "pay_test_id")
    private Long payTestId;

    @ApiModelProperty(value = "测试支付名称")
    @TableField(value = "pay_test_name")
    private String payTestName;

    @ApiModelProperty(value = "测试支付描述")
    @TableField(value = "pay_test_desc")
    private String payTestDesc;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "创建人标识")
    @TableField(value = "create_user")
    private Long createUser;

    @ApiModelProperty(value = "最新更新时间")
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty(value = "最新更新人标识")
    @TableField(value = "update_user")
    private Long updateUser;

    @ApiModelProperty(name = "是否删除 0否 1是",notes = "")
    @TableField(value = "deleted",select = false)
    @TableLogic
    private Integer deleted;

    @ApiModelProperty(value = "所属用户标识")
    @TableField(value = "user_test_id")
    private Long userTestId;


}
