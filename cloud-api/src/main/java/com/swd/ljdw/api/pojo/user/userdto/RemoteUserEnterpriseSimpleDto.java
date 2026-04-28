package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @description: 用户企业简易信息
 * @author: yanliang
 * @create: 2025-05-22 11:37
 **/
@Data
public class RemoteUserEnterpriseSimpleDto implements Serializable {

	@ApiModelProperty (value = "用户id 实际以employee_id传入")
	private Long userId;

	@ApiModelProperty (value = "客户账号")
	private String userAccount;

	@ApiModelProperty (value = "客户名称")
	private String userName;

	@ApiModelProperty(value = "业务员")
	private String salesPerson;

	@ApiModelProperty(value = "所属业务员账号")
	private String salesPersonAccount;

	@ApiModelProperty (value = "父id")
	private Long parentId;

	@ApiModelProperty (value = "父级链路")
	private String parentLink;

	@ApiModelProperty (value = "企业id")
	private Long entId;

	@ApiModelProperty (value = "企业名称（客户名称）")
	private String entName;

	@ApiModelProperty (value = "企业类型 参考EnterpriseConstant.EntTypeBit")
	private Integer entType;

	@ApiModelProperty ("下级经销商信息")
	private List<RemoteUserEnterpriseSimpleDto> children;

	// 添加子节点
	public void addChild (RemoteUserEnterpriseSimpleDto child) {

		if (CollectionUtils.isEmpty(children)) {
			children = new ArrayList<>();
		}
		this.children.add(child);
	}
}
