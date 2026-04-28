package com.swd.ljdw.function.pack.entity.pojo.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class UploadBuriedPointDTO {

    @ApiModelProperty("埋点类型：埋点类型：1.点击活动弹窗 2.h5页面点击人数 3.首页-亲友守护按钮 4.我的-亲友守护按钮 5.添加好友页面-微信邀请好友按钮")
    private Integer type;

}