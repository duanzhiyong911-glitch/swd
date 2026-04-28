package com.swd.ljdw.device.enums;

import lombok.Getter;

@Getter
public enum SqlInjection {

	RESOURCE_FUNC("resource_func", "资源消耗函数（sleep/benchmark等）"),
	OP_FUNC_COMBINATION("op_func_combination", "运算符+函数/括号组合（XOR(、AND(等）"),
	SQL_OPERATOR("sql_operator", "语法级SQL运算符（XOR/AND/OR）"),
	MALICIOUS_SYNTAX("malicious_syntax", "恶意语法符号（;、--、union select等）");
	SqlInjection (String ruleId, String ruleDesc) {

		this.ruleId   = ruleId;
		this.ruleDesc = ruleDesc;
	}

	private String ruleId;

	private String ruleDesc;

}
