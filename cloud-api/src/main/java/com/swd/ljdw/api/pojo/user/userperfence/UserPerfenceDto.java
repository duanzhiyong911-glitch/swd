/**
 * 
 */
package com.swd.ljdw.api.pojo.user.userperfence;

import com.swd.ljdw.commons.constant.Preference;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**用户偏好设置
 *  @author gsb
 *
 * @date 2020年4月8日
 * @see Preference
 */
@Data
@ApiModel(description = "用户偏好设置实体")
public class UserPerfenceDto {

	@ApiModelProperty(value = "归属id", required = true)
	private Long fkId;
	@ApiModelProperty(hidden = true)
	private Integer fkIdType;

	@ApiModelProperty(value = "用户名", required = true)
	private String userName;

	@ApiModelProperty(value = "偏好设置字符串", required = true)
	private String perfenceString;

	@ApiModelProperty(value = "偏好设置Id", required = true)
	private Long perfenceId;
	
}
