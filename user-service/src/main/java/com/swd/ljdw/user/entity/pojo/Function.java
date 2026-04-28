/**
 * 
 */
package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 *  @author gsb
 *
 * @date 2020年6月5日  
 */
@ApiModel(value="Function", description="功能")
public class Function {
    /**功能名称*/
	@ApiModelProperty(value = "功能名称")
	private String functionName;
	/**id*/
	@ApiModelProperty(value = "功能id")
	private Integer functionId;
	/**parentId*/
	@ApiModelProperty(value = "父级id")
	private Integer parentId;
	@ApiModelProperty(value = "功能列表")
	private List<Function> functions; 

	public String getFunctionName() {
		return functionName;
	}

	public void setFunctionName(String functionName) {
		this.functionName = functionName;
	}

	public Integer getFunctionId() {
		return functionId;
	}

	public void setFunctionId(Integer functionId) {
		this.functionId = functionId;
	}

	public Integer getParentId() {
		return parentId;
	}

	public void setParentId(Integer parentId) {
		this.parentId = parentId;
	}

	public List<Function> getFunctions() {
		return functions;
	}

	public void setFunctions(List<Function> functions) {
		this.functions = functions;
	}

	@Override
	public String toString() {
		return "Function [functionName=" + functionName + ", functionId=" + functionId + ", parentId=" + parentId
				+ ", functions=" + functions + "]";
	}

	
}
