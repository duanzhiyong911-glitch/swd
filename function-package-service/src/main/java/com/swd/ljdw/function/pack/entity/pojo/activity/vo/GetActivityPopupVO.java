package com.swd.ljdw.function.pack.entity.pojo.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 活动弹窗
 * @create 2023-10-13 15:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetActivityPopupVO {

    @ApiModelProperty(value = "弹窗id")
    private Integer popupId;
    @ApiModelProperty(value = "图片 url")
    private String imgUrl;
    @ApiModelProperty(value = "点击图片的行为 枚举（0：无  1：跳转 h5 2：跳转到购买关联好友增值服务页面 3:跳转到关联好友页面）")
    private Integer clickEvent;
    @ApiModelProperty(value = "h5Url")
    private String h5Url;
    @ApiModelProperty(value = "是否显示不再提示按钮")
    private Integer isShowNoPopupButton;
    @ApiModelProperty(value = "是否仅弹一次（关闭或者点击弹窗按钮皆需要不在弹出）")
    private Integer isPopupOnce;
    @ApiModelProperty(value = "是否点击图片后不再弹出")
    private Integer isNoLongerPopupWhenClick;
    @ApiModelProperty(value = "点击对应的埋点场景")
    private Integer buriedScene;
}
