package com.swd.ljdw.api.pojo.user.userdto;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;


@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class RemoteGetResourceFkIdDto implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "用户类型")
	private Integer userType;

	@ApiModelProperty(value = "用户ID")
	private Long userId;

	@ApiModelProperty(value = "组织ID")
	private Long entId;

}
