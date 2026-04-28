package com.swd.ljdw.alarm.util;

import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;

/**
 * @description: 受限驾驶时段拆分工具
 * @author: yanliang
 * @create: 2025-12-25 19:42
 **/
public class TimeSubtractUtil {


	// 一天的总分钟数（用于时间比较）
	private static final int MINUTES_PER_DAY = 24 * 60;
	// 当天最后一分钟（23:59）的分钟数
	private static final int LAST_MINUTE_OF_DAY = 23 * 60 + 59;
	// 当天第一分钟（00:00）的分钟数
	private static final int FIRST_MINUTE_OF_DAY = 0;
	// 无效时间段标记
	private static final String INVALID_PERIOD = "00:00-00:00";

	/**
	 * 处理整段时间字符串，每个时间点减8小时，跨天拆分，过滤无效时间段
	 * @param originalStr 原始时间段字符串（格式：00:00-08:00;08:00-16:00）
	 * @return 减8小时后（含跨天拆分+过滤无效时段）的时间段字符串
	 * @throws IllegalArgumentException 输入格式非法时抛出异常
	 */
	public static String processTimePeriods(String originalStr) {
		// 空值校验
		if (StringUtils.isBlank(originalStr)) {
			return StringUtils.EMPTY;
		}

		// 拆分多个时间段（按;分割）
		String[] periods = originalStr.trim().split(";");
		List<String> processedPeriods = new ArrayList<>();

		// 遍历处理每个时间段
		for (String period : periods) {
			String[] timeParts = period.split("-");
			// 格式校验：每个时间段必须是 开始时间-结束时间 格式
			if (timeParts.length != 2) {
				throw new IllegalArgumentException("时间段格式错误：" + period + "，正确格式如 00:00-08:00");
			}

			// 分别处理开始时间和结束时间（减8小时）
			String newStart = subtract8Hours(timeParts[0].trim());
			String newEnd = subtract8Hours(timeParts[1].trim());

			// 处理单个时间段（判断是否跨天，跨天则拆分）
			List<String> splitPeriods = splitCrossDayPeriod(newStart, newEnd);

			// 过滤无效时间段（00:00-00:00）并添加到结果列表
			for (String splitPeriod : splitPeriods) {
				if (!isInvalidPeriod(splitPeriod)) {
					processedPeriods.add(splitPeriod);
				}
			}
		}

		// 拼接所有处理后的时间段（按;分隔）
		return String.join(";", processedPeriods);
	}

	/**
	 * 单个时间点减8小时（24小时制，24:00 转为 00:00）
	 * @param timeStr 时间字符串（格式：HH:MM）
	 * @return 减8小时后的时间字符串（格式：HH:MM）
	 * @throws IllegalArgumentException 时间格式非法时抛出异常
	 */
	private static String subtract8Hours(String timeStr) {
		// 格式校验
		if (timeStr == null || timeStr.trim().isEmpty()) {
			throw new IllegalArgumentException("时间字符串不能为空");
		}
		String[] timeParts = timeStr.trim().split(":");
		if (timeParts.length != 2) {
			throw new IllegalArgumentException("时间格式错误：" + timeStr + "，正确格式如 00:00");
		}

		// 解析小时和分钟
		int hour;
		int minute;
		try {
			hour = Integer.parseInt(timeParts[0]);
			minute = Integer.parseInt(timeParts[1]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("时间格式错误：" + timeStr + "，小时/分钟必须为数字", e);
		}

		// 校验小时和分钟的合法性
		if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
			throw new IllegalArgumentException("时间值非法：" + timeStr + "，小时范围0-23，分钟范围0-59");
		}

		// 小时减8，处理跨天（负数）情况
		hour -= 8;
		if (hour < 0) {
			hour += 24;
		}

		// 24:00 转为 00:00
		if (hour == 24) {
			hour = 0;
		}

		// 格式化为两位数字（补0）
		return String.format("%02d:%02d", hour, minute);
	}

	/**
	 * 判断时间段是否跨天，跨天则拆分为两段（start-23:59;00:00-end）
	 * @param start 处理后的开始时间（HH:MM）
	 * @param end 处理后的结束时间（HH:MM）
	 * @return 拆分后的时间段列表（非跨天则仅含1个元素，跨天则含2个）
	 */
	private static List<String> splitCrossDayPeriod(String start, String end) {
		List<String> result = new ArrayList<>();

		// 将时间转换为分钟数，方便比较
		int startMinutes = timeToMinutes(start);
		int endMinutes = timeToMinutes(end);

		// 判断是否跨天：结束时间分钟数 < 开始时间分钟数
		if (endMinutes < startMinutes) {
			// 跨天：拆分为 [start-23:59, 00:00-end]
			result.add(start + "-23:59");
			result.add("00:00-" + end);
		} else {
			// 非跨天：直接保留原时间段
			result.add(start + "-" + end);
		}

		return result;
	}

	/**
	 * 将时间字符串（HH:MM）转换为当天的总分钟数（用于比较）
	 * @param timeStr 时间字符串（HH:MM）
	 * @return 分钟数（如 16:02 → 16*60+2=962）
	 */
	private static int timeToMinutes(String timeStr) {
		String[] parts = timeStr.split(":");
		int hour = Integer.parseInt(parts[0]);
		int minute = Integer.parseInt(parts[1]);
		return hour * 60 + minute;
	}

	/**
	 * 判断时间段是否为无效时段（00:00-00:00）
	 * @param period 时间段字符串（格式：HH:MM-HH:MM）
	 * @return true=无效，false=有效
	 */
	private static boolean isInvalidPeriod(String period) {
		return INVALID_PERIOD.equals(period);
	}


	// 构建兼容有无秒的时间解析器（处理20:00和01:00:00两种格式）
	private static final DateTimeFormatter DATETIME_FORMATTER = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd HH:mm")
	                                                                                          .optionalStart()
	                                                                                          .appendPattern(":ss")
	                                                                                          .optionalEnd()
	                                                                                          .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
	                                                                                          .toFormatter();

	// 时分格式器（用于输出）
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

	/**
	 * 核心处理方法：拆分时间字符串，处理跨天逻辑，并过滤00:00-00:00时段
	 * @param input 原始时间字符串
	 * @return 处理后的时段字符串
	 */
	public static String splitTimeSegments(String input) {
		List<String> finalSegments = new ArrayList<>();
		String[] timeRanges = input.split(";");

		for (String timeRange : timeRanges) {
			String[] startEnd = timeRange.split("~");
			if (startEnd.length != 2) {
				throw new IllegalArgumentException("时间段格式错误：" + timeRange);
			}

			LocalDateTime startTime = LocalDateTime.parse(startEnd[0].trim(), DATETIME_FORMATTER);
			LocalDateTime endTime = LocalDateTime.parse(startEnd[1].trim(), DATETIME_FORMATTER);

			if (!startTime.toLocalDate().equals(endTime.toLocalDate())) {
				// 跨天拆分
				LocalDateTime day1End = startTime.toLocalDate().atTime(23, 59);
				String segment1 = String.format("%s-%s",
						startTime.format(TIME_FORMATTER),
						day1End.format(TIME_FORMATTER));
				// 添加前先判断是否为无效时段
				if (!segment1.equals(INVALID_PERIOD)) {
					finalSegments.add(segment1);
				}

				LocalDateTime day2Start = endTime.toLocalDate().atTime(0, 0);
				String segment2 = String.format("%s-%s",
						day2Start.format(TIME_FORMATTER),
						endTime.format(TIME_FORMATTER));
				// 核心修改：过滤00:00-00:00
				if (!segment2.equals(INVALID_PERIOD)) {
					finalSegments.add(segment2);
				}
			} else {
				// 不跨天处理，同样过滤无效时段
				String segment = String.format("%s-%s",
						startTime.format(TIME_FORMATTER),
						endTime.format(TIME_FORMATTER));
				if (!segment.equals(INVALID_PERIOD)) {
					finalSegments.add(segment);
				}
			}
		}

		return String.join(";", finalSegments);
	}

	// 测试示例（覆盖跨天拆分、过滤无效时段、非跨天场景）
	public static void main(String[] args) {
//		// 测试用例1：核心跨天拆分+过滤无效时段（00:00-08:00 → 16:00-00:00 → 拆分后16:02-23:59 + 00:00-00:00 → 过滤后仅保留16:02-23:59）
//		String originalTime1 = "00:00-08:00";
//		try {
//			String result1 = processTimePeriods(originalTime1);
//			System.out.println("原始时间段：" + originalTime1);
//			System.out.println("减8小时后：" + result1); // 预期：16:00-23:59
//		}
//		catch (IllegalArgumentException e) {
//			System.err.println("处理失败：" + e.getMessage());
//		}
//
//		// 测试用例2：跨天拆分场景（00:02-08:02 → 16:02-00:02 → 拆分后16:02-23:59;00:00-00:02 → 无无效时段，全部保留）
//		String originalTime2 = "00:02-08:02";
//		try {
//			String result2 = processTimePeriods(originalTime2);
//			System.out.println("\n原始时间段：" + originalTime2);
//			System.out.println("减8小时后：" + result2); // 预期：16:02-23:59;00:00-00:02
//		}
//		catch (IllegalArgumentException e) {
//			System.err.println("处理失败：" + e.getMessage());
//		}
//
//		// 测试用例3：多时间段混合（含跨天+非跨天+无效时段过滤）
//		String originalTime3 = "00:00-08:00;08:00-16:00";
//		try {
//			String result3 = processTimePeriods(originalTime3);
//			System.out.println("\n原始时间段：" + originalTime3);
//			System.out.println("减8小时后：" + result3); // 预期：16:00-23:59;00:00-08:00
//		}
//		catch (IllegalArgumentException e) {
//			System.err.println("处理失败：" + e.getMessage());
//		}
//
//		// 测试用例4：纯无效时间段（00:00-00:00 → 过滤后无结果）
//		String originalTime4 = "00:00-00:00";
//		try {
//			String result4 = processTimePeriods(originalTime4);
//			System.out.println("\n原始时间段：" + originalTime4);
//			System.out.println("减8小时后：" + result4); // 预期：空字符串
//		}
//		catch (IllegalArgumentException e) {
//			System.err.println("处理失败：" + e.getMessage());
//		}
//
//		// 测试用例5：非跨天场景（23:30-01:00 → 15:30-17:00 → 不拆分，无无效时段）
//		String originalTime5 = "23:30-01:00";
//		try {
//			String result5 = processTimePeriods(originalTime5);
//			System.out.println("\n原始时间段：" + originalTime5);
//			System.out.println("减8小时后：" + result5); // 预期：15:30-17:00
//		}
//		catch (IllegalArgumentException e) {
//			System.err.println("处理失败：" + e.getMessage());
//		}
//
//
//
//		String originalTime6 = "00:00-08:00;08:00-16:00";
//		String processedTime6 = processTimePeriods(originalTime6);
//		System.out.println("\n原始时间段："+originalTime6);
//		System.out.println("处理后的时间：" + processedTime6);
//
//
//		String originalTime7 = "23:30-01:00";
//		String processedTime7 = processTimePeriods(originalTime7);
//		System.out.println("\n原始时间段："+originalTime7);
//		System.out.println("处理后的时间2：" + processedTime7);
//
//		String originalTime8="14:18-17:18;";
//		String processedTime8 = processTimePeriods(originalTime8);
//		System.out.println("\n原始时间段："+originalTime8);
//		System.out.println("处理后的时间3：" + processedTime8);
//
//		String originalTime9="00:02-07:02;11:59-14:59";
//		String processedTime9 = processTimePeriods(originalTime9);
//		System.out.println("\n原始时间段："+originalTime9);
//		System.out.println("处理后的时间4：" + processedTime9);
//
//
//		String originalTime10="00:02-08:02";
//		String processedTime10 = processTimePeriods(originalTime10);
//		System.out.println("\n原始时间段："+originalTime10);
//		System.out.println("处理后的时间5：" + processedTime10);




//		// 测试1：核心跨天+分钟边界（00:59-08:59 → 16:59-00:59 → 拆分后16:59-23:59;00:00-00:59）
//		testCase("00:59-08:59", "16:59-23:59;00:00-00:59");
//
//		// 测试2：原始时段逆序（08:00-00:00 → 00:00-16:00 → 非跨天，保留）
//		testCase("08:00-00:00", "00:00-16:00");
//
//		// 测试3：非标准时间格式（8:2-16:2 → 00:02-08:02 → 拆分后00:02-08:02）
//		testCase("8:2-16:2", "00:02-08:02");
//
//		// 测试4：24:00兼容（24:00-08:00 → 16:00-00:00 → 拆分后16:00-23:59）
//		testCase("24:00-08:00", "16:00-23:59");
//
//		// 测试5：开始=结束的无效时段（08:00-08:00 → 过滤后空）
//		testCase("08:00-08:00", "");
//
//		// 测试6：混合有效+无效时段（00:00-08:00;08:00-08:00;16:00-24:00）
//		testCase("00:00-08:00;08:00-08:00;16:00-24:00", "16:00-23:59;08:00-16:00");
//
//		// 测试7：原始跨天时段（23:59-00:01 → 15:59-16:01 → 非跨天，保留）
//		testCase("23:59-00:01", "15:59-16:01");
//
//		// 测试8：空/全空格输入（返回空）
//		testCase("   ", "");
//
//		// 测试9：多分隔符空段（00:00-08:00;;08:00-16:00 → 16:00-23:59;00:00-08:00）
//		testCase("00:00-08:00;;08:00-16:00", "16:00-23:59;00:00-08:00");
//
//		// 测试10：极端分钟值（23:59-08:59 → 15:59-00:59 → 拆分后15:59-23:59;00:00-00:59）
//		testCase("23:59-08:59", "15:59-23:59;00:00-00:59");




		// 定义测试用例：格式为 [用例描述, 输入字符串, 预期输出]
		String[][] testCases = {
				// 1. 基础正常场景（原示例）
				{"基础场景-跨天+单天组合", "2025-12-25 20:00~2025-12-26 01:00:00;2025-12-26 02:00:00~2025-12-26 08:00:00", "20:00-23:59;00:00-01:00;02:00-08:00"},
				// 2. 边界场景1：跨天且结束时间刚好是次日00:00
				{"边界场景-跨天结束于00:00", "2025-12-25 22:30~2025-12-26 00:00", "22:30-23:59;00:00-00:00"},
				// 3. 边界场景2：单天且结束时间是23:59
				{"边界场景-单天结束于23:59", "2025-12-26 20:00~2025-12-26 23:59:00", "20:00-23:59"},
				// 4. 边界场景3：单天且开始时间是00:00
				{"边界场景-单天开始于00:00", "2025-12-26 00:00~2025-12-26 06:00", "00:00-06:00"},
				// 5. 边界场景4：跨天且开始时间是23:59
				{"边界场景-跨天开始于23:59", "2025-12-25 23:59~2025-12-26 00:30", "23:59-23:59;00:00-00:30"},
				// 6. 边界场景5：多个跨天时间段组合
				{"边界场景-多跨天组合", "2025-12-25 23:00~2025-12-26 00:10;2025-12-26 23:00~2025-12-27 01:00", "23:00-23:59;00:00-00:10;23:00-23:59;00:00-01:00"},
				// 7. 异常场景：格式错误（缺少~）
				{"异常场景-格式错误（无~）", "2025-12-25 20:002025-12-26 01:00", "预期抛出IllegalArgumentException"},
				// 8. 异常场景：格式错误（时间不完整）
				{"异常场景-格式错误（时间缺失）", "2025-12-25~2025-12-26 01:00", "预期抛出DateTimeParseException"}};

		// 执行所有测试用例
		for (int i = 0; i < testCases.length; i++) {
			String caseDesc = testCases[i][0];
			String input = testCases[i][1];
			String expected = testCases[i][2];

			System.out.println("=== 测试用例 " + (i + 1) + "：" + caseDesc + " ===");
			try {
				String actual = splitTimeSegments(input);
				boolean pass = actual.equals(expected);
				System.out.println("输入：" + input);
				System.out.println("预期输出：" + expected);
				System.out.println("实际输出：" + actual);
				System.out.println("测试结果：" + (pass ? "✅ 通过" : "❌ 失败"));
			} catch (Exception e) {
				System.out.println("输入：" + input);
				System.out.println("预期结果：" + expected);
				System.out.println("实际异常：" + e.getClass().getSimpleName() + " - " + e.getMessage());
				System.out.println("测试结果：" + (expected.contains(e.getClass().getSimpleName()) ? "✅ 通过" : "❌ 失败"));
			}
			System.out.println(); // 空行分隔
		}
	}


	private static void testCase(String input, String expected) {
		try {
			String actual = processTimePeriods(input);
			boolean pass = actual.equals(expected);
			System.out.println("测试" + (pass ? "通过" : "失败"));
			System.out.println("输入：" + input);
			System.out.println("预期：" + expected);
			System.out.println("实际：" + actual);
			System.out.println("------------------------");
		} catch (Exception e) {
			System.out.println("测试失败（异常）：" + input);
			System.out.println("异常信息：" + e.getMessage());
			System.out.println("------------------------");
		}
	}
}
