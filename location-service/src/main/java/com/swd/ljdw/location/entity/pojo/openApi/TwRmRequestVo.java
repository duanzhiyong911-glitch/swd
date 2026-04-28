package com.swd.ljdw.location.entity.pojo.openApi;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 台湾锐猛经销商请求参数
 * @author: yanliang
 * @create: 2025-04-17 15:48
 **/

@Data
@Accessors(chain = true)
public class TwRmRequestVo {


	/**
	 * 日期
	 */
	private String datE_YYYYMMDD;

	/**
	 * 時分秒
	 */
	private String timE_HHMMSS;

	/**
	 * 車牌號碼
	 */
	private String caR_NO;

	/**
	 * 纬度
	 */
	private Double latitude;

	/**
	 * 经度
	 */
	private Double longitude;

	/**
	 * 方向
	 */
	private Integer direction;

	/**
	 * 溫度(前：回風處-可null)
	 */
	private Integer tempaturE_F;

	/**
	 * 溫度(中：車廂-可null)
	 */
	private Integer tempaturE_M;

	/**
	 * 溫度(後：尾門-可null)
	 */
	private Integer tempaturE_E;

	/**
	 * 卫星数
	 */
	private Integer satellites;

	/**
	 * 車輛狀態：1熄火,2怠速,3行駛
	 */
	private Integer caR_STATE;

	/**
	 * 車輛回傳註碼：1正常,2補傳
	 */
	private Integer caR_IO;

	/**
	 * 行車速度
	 */
	private Integer speed;

	/**
	 * 道路速限-可null
	 */
	private Integer speeD_LIMIT;

	/**
	 * 異常狀態：1急加速,2急減速,3碰撞-可null
	 */
	private Integer caR_ABNORMAL;


	/**
	 * 固定 REMOTRONICS
	 */
	private String gpS_VENDOR;

	/**
	 * gps经纬度解析地址
	 */
	private String gpS_ADDRESS;

	private Integer latitudE_APP;

	private Integer longitudE_APP;
}
