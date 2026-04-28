import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-12-01 17:20
 **/
@Data
public class ExcelTest {


	@ExcelProperty (value = "客户账号", index = 0)
	private String userAccount;

	@ExcelProperty (value = "客户名称", index = 1)
	private String userName;

	@ExcelProperty (value = "销售人员", index = 2)
	private String salesPerson;

	@ExcelProperty (value = "所属业务员账号", index = 3)
	private String salesPersonAccount;

	@ExcelProperty (value = "客户设备流失量", index = 4)
	private Integer lossCount;

	@ExcelProperty (value = "客户未续费设备总量", index = 5)
	private Integer unrenewedCount;

	@ExcelProperty (value = "客户设备下个月预测到期量", index = 6)
	private Integer nextMonthExpire;

	@ExcelProperty (value = "设备续费率", index = 7)
	private BigDecimal renewalRate;

	@ExcelProperty (value = "使用硬件设备，并在当月使用Iot平台的卡有流量消耗", index = 8)
	private Integer notUsedIot;

	@ExcelProperty (value = "客户设备总数(包含下级，设备 !=已过期、未激活)", index = 9)
	private Integer totalDevice;

	@ExcelProperty (value = "客户直属设备数（设备状态 !=已过期、未激活)", index = 10)
	private Integer ownedDevice;

	@ExcelProperty (value = "客户设备月活跃量(直属设备)", index = 11)
	private Integer monthActiveCount;

	@ExcelProperty (value = "客户待续费直属设备总量（当月将要停止服务的设备总量）", index = 12)
	private Integer waitRenewalCount;

	@ExcelProperty (value = "统计类型", index = 13)
	private String statisticalType;

	@ExcelProperty (value = "数据统计日期 （如2025-05-01，代表5月，其他月份依此类推）", index = 14)
	private String statisticalDate;


	public String getUniqueKey() {
		// 1. 拼接所有去重字段（处理空值，避免Null）
		StringBuilder sb = new StringBuilder();
		sb.append(StringUtils.defaultString(userAccount))
		  .append("|")
		  .append(StringUtils.defaultString(salesPerson))
		  .append("|")
		  .append(StringUtils.defaultString(salesPersonAccount))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(lossCount)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(unrenewedCount)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(nextMonthExpire)))
		  .append("|")
		  .append(StringUtils.defaultString(renewalRate.toString()))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(notUsedIot)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(totalDevice)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(ownedDevice)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(monthActiveCount)))
		  .append("|")
		  .append(StringUtils.defaultString(String.valueOf(waitRenewalCount)));

		// 2. MD5压缩为32位固定长度字符串
		return DigestUtils.md5Hex(sb.toString());
	}

	public String getSecondUniqueKey () {

		StringBuilder sb = new StringBuilder();
		if (Objects.nonNull(userAccount)) {
			sb.append(userAccount);
		}
		if (Objects.nonNull(userName)) {
			sb.append("|").append(userName);
		}
		if (Objects.nonNull(salesPerson)) {
			sb.append("|").append(salesPerson);
		}
		if (Objects.nonNull(salesPersonAccount)) {
			sb.append("|").append(salesPersonAccount);
		}
		return DigestUtils.md5Hex(sb.toString());
	}


	public boolean dataIsNotEmpty () {

		return lossCount != 0
				|| unrenewedCount != 0
				|| nextMonthExpire != 0
				|| notUsedIot != 0
				|| totalDevice != 0
				|| ownedDevice != 0
				|| monthActiveCount != 0
				|| waitRenewalCount != 0;
	}
}
