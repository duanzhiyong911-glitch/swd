package com.swd.ljdw.user.constant;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * 统计账号配置常量
 * @author Mayn
 */


@Getter
public enum StatisticalAccountConstants {

	MAIN("部门主账号", "jtkhb", 1374L),
	LYH("刘越华", "集团业务部01", 1867L),
	YZN("杨振宁", "集团业务部21", 18320L),
	GHY("高弘烨", "集团业务部22", 1905507704433016832L),
	GJP("冯键鹏", "集团业务部23", 1921868692681916416L),

	MAIN_ABROAD("部门主账号", "jtkhb", 37392L),
	LYH_ABROAD("刘越华", "集团业务部01", 3512L),
	YZN_ABROAD("杨振宁", "集团业务部21", 128295L),
	GHY_ABROAD("高弘烨", "集团业务部22", 182302L),
	GJP_ABROAD("冯键鹏", "集团业务部23", 133131L),
	RAINBOW("Rainbow", "02SEEWORLD Technology", 2879L),
	MANDY("Mandy", "04SEEWORLD Technology", 2881L),
	POPPY("Poppy", "13SEEWORLD Technology", 58855L),
	ANGEL("Angel", "SEEWORLD Technology 16", 110741L),
	NANA("Nana", "20SEEWORLD Technology", 190676L),
	SUGAR("Sugar", "07SEEWORLD Technology", 2885L),
	CHLOE("Chloe", "09SEEWORLD Technology", 3559L),
	VIVIAN("Vivian", "03SEEWORLD Technology", 7630L),
	VICTOR("Victor", "05SEEWORLD Technology", 2883L),
	LEILA("Leila", "16SEEWORLD Technology", 119923L);


	/**
	 * 销售员
	 */
	private String salesperson;

	/**
	 * 账号
	 */
	private String account;

	/**
	 * 账户id
	 */
	private Long accountId;

	public static String getAccountByUserId (Long accountId) {

		return Stream
				.of(StatisticalAccountConstants.values())
				.filter(s -> accountId.equals(s.getAccountId()))
				.map(StatisticalAccountConstants::getAccount)
				.findFirst()
				.orElse("");
	}

	public static StatisticalAccountConstants getAccount (Long accountId) {

		return Stream
				.of(StatisticalAccountConstants.values())
				.filter(s -> accountId.equals(s.getAccountId()))
				.findFirst()
				.orElse(null);
	}


	StatisticalAccountConstants (String salesperson, String account,Long accountId) {

		this.salesperson = salesperson;
		this.account     = account;
		this.accountId   = accountId;
	}
}
