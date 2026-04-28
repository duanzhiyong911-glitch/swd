package com.swd.ljdw.commons.pojo;

import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.query.EntTypeCommonReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;
import java.util.Optional;

@Data
@ApiModel(value = "登录用户实体")
public class TokenUser extends BUser{
    /** 登录用户类型：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户,实体常量UserConstant */
    @ApiModelProperty("登录用户类型：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户")
    private Integer userType;
    /** 用户id */
    @ApiModelProperty("用户id")
    private Long userId;
    /** 登录名 */
    @ApiModelProperty("登录名")
    private String userName;
    /** 登录密码 */
    @ApiModelProperty("登录密码")
    private String password;
    /** 企业id */
    @ApiModelProperty("企业id")
    private Long entId;
    /** 企业类型 */
    @ApiModelProperty("企业类型：0.经销商 1.服务商 2.政企 3.普通用户")
    private Integer entType;
    /** 昵称 */
    @ApiModelProperty("昵称")
    private String nickName;
    /** 手机号码 */
    @ApiModelProperty("手机号码")
    private String phone;
    /** 联系人 */
    @ApiModelProperty("联系人")
    private String linkMan;
    /** 邮箱 */
    @ApiModelProperty("邮箱")
    private String email;
    /** 地址 */
    @ApiModelProperty("地址")
    private String address;
    /** 邮政编码 */
    @ApiModelProperty("邮政编码")
    private String postcode;
    /** 头像链接 */
    @ApiModelProperty("头像链接")
    private String imageUrl;
    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;
    /** 状态：0.可用 1.停用 */
    @ApiModelProperty("状态：0.可用 1.停用")
    private Integer status;
    /** 时区 */
    @ApiModelProperty("时区")
    private Integer timeZone;
    /** 语言 */
    @ApiModelProperty("语言")
    private String lang;
    /** 角色id，目前是一对一 */
    @ApiModelProperty("角色id，目前是一对一")
    private Long roleId;
    /** 部门id */
    @ApiModelProperty("部门id")
    private Long deptId;
    //2024/5/7新增字段 客户端类型  1-pc 2-安卓 3-ios 实体常量见ClientTypeConstant
    @ApiModelProperty("客户端类型  1-pc 2-安卓 3-ios")
    private Integer clientType;
    //2024/5/7新增字段 业务线  1.toB 2.toC
    @ApiModelProperty("业务线  1.toB 2.toC")
    private Integer buzType;
    /** 是否属于顶级组织 */
    @ApiModelProperty("是否属于顶级组织")
    private Boolean rootEntEmployee;
    @ApiModelProperty("时间制格式: 0.24小时制, 1.12小时制")
    private String timeScale;
    @ApiModelProperty("里程设置")
    private String mileageUnit;
    @ApiModelProperty("组织类型")
    private Integer objectType;


    public EntTypeCommonReq getEntTypeCommonReq(){
        return new EntTypeCommonReq(entId, entType, deptId, userId);
    }
    
    public String getTimeScale() {
        return Optional.ofNullable(this.timeScale).orElse("0");
    }
    
    public String getMileageUnit() {
        return Optional.ofNullable(this.mileageUnit).orElse(MileageConstant.PREFENCE_KM);
    }

    public String getSpeedUnit() {
        return Objects.equals(getMileageUnit(), MileageConstant.PREFENCE_KM) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
    }
}
