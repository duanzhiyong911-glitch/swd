package com.swd.ljdw.function.pack.entity.pojo.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 好友信息
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WeCharInvitationInfoVO {

    @ApiModelProperty(value = "邀请标题")
    private String title;

    @ApiModelProperty(value = "邀请人用户名称")
    private String name;

    @ApiModelProperty(value = "邀请人用户头像图片")
    private String iconUrl;

    @ApiModelProperty(value = "H5的Url，带邀请码和设备id和应用场景类型")
    private String url;

    @ApiModelProperty(value = "邀请信息")
    private String msg;

}
