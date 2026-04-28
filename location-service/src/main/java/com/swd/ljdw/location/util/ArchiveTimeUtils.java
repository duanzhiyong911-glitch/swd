package com.swd.ljdw.location.util;

import com.swd.ljdw.location.entity.dto.mileage.ArchiveTimeDto;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class ArchiveTimeUtils {

    // ========== 常量定义 ==========
    /**
     * 归档边界时间：15:59:59
     */
    private static final int ARCHIVE_HOUR = 15;
    private static final int ARCHIVE_MINUTE = 59;
    private static final int ARCHIVE_SECOND = 59;

    // ========== 公共方法 ==========

    /**
     * 获取归档分段时间（支持按客户时区计算归档边界）。
     *
     * <p>总体规则：</p>
     * <ul>
     *   <li>入参 {@code startTime}/{@code endTime} 约定为 UTC 时间字符串（格式：yyyy-MM-dd HH:mm:ss）。</li>
     *   <li>归档边界定义为：<b>客户所在时区"昨天的 15:59:59"对应的 UTC 时间点</b>。</li>
     *   <li>当不传时区偏移量时，默认认为"客户时区 = 当前 JVM 系统时区"。</li>
     * </ul>
     *
     * <p>根据查询时间区间和归档边界的关系，将区间拆分为三类时间段：</p>
     * <ul>
     *   <li><b>归档前非整点区间（beforArchiveStart/beforArchiveEnd）</b>：
     *   当开始时间不是整点时，记录开始时间到第一个整点之间的部分。</li>
     *   <li><b>归档区间（archiveStartTime/archiveEndTime）</b>：
     *   主要承载历史归档数据，按整小时对齐，必要时将尾部 59:59 合并入归档，避免多拆 after 段。</li>
     *   <li><b>归档后实时区间（afterArchiveStart/afterArchiveEnd）</b>：
     *   归档时间点之后的实时数据区间，使用原始开始/结束时间（不强制整点对齐）。在"完全在归档时间之前"的场景中，
     *   该字段也用于承载结束时间所在小时内的非整点部分。</li>
     * </ul>
     *
     * <p>处理逻辑分为三种情况：</p>
     * <ul>
     *   <li><b>情况1：查询区间完全在归档时间之后</b> → 仅设置 afterArchiveStart/afterArchiveEnd。</li>
     *   <li><b>情况2：查询区间完全在归档时间之前或等于归档时间</b> →
     *   可能包含 beforArchiveStart/beforArchiveEnd、archiveStartTime/archiveEndTime、
     *   afterArchiveStart/afterArchiveEnd；结束为 59:59 且满足整点关系时，会将尾小时并入归档避免拆 after。</li>
     *   <li><b>情况3：查询区间跨越归档时间点</b> → 同时包含 archiveStartTime/archiveEndTime 和 afterArchiveStart/afterArchiveEnd。</li>
     * </ul>
     *
     * <p>返回的 {@link ArchiveTimeDto} 字段含义：</p>
     * <ul>
     *   <li><b>beforArchiveStart/beforArchiveEnd</b>：开始时间到第一个整点之间的时间段（仅当开始时间非整点且存在有效归档区间时）。</li>
     *   <li><b>archiveStartTime/archiveEndTime</b>：历史归档数据时间范围（以整小时为主，必要时以 59:59 结尾）。</li>
     *   <li><b>afterArchiveStart/afterArchiveEnd</b>：归档后实时数据范围，或结束时间所在小时内的非整点部分。</li>
     * </ul>
     *
     * <p>示例（以系统默认时区为客户时区）：</p>
     * <pre>
     * 示例1：查询今天的数据（完全在归档时间之后）
     *   输入：startTime="2025-12-13 01:00:00", endTime="2025-12-13 02:00:00"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：archiveStartTime=null, archiveEndTime=null,
     *        afterArchiveStart="2025-12-13 01:00:00", afterArchiveEnd="2025-12-13 02:00:00"
     *
     * 示例1.1：查询今天的数据（非整点开始）
     *   输入：startTime="2025-12-13 01:10:00", endTime="2025-12-13 02:00:00"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：archiveStartTime=null, archiveEndTime=null,
     *        afterArchiveStart="2025-12-13 01:10:00", afterArchiveEnd="2025-12-13 02:00:00"
     *
     * 示例2：查询历史数据（完全在归档时间之前，整点开始和结束）
     *   输入：startTime="2025-11-01 10:00:00", endTime="2025-11-30 10:00:00"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：archiveStartTime="2025-11-01 10:00:00", archiveEndTime="2025-11-30 10:00:00",
     *        afterArchiveStart=null, afterArchiveEnd=null
     *
     * 示例2.1：查询历史数据（完全在归档时间之前，非整点结束）
     *   输入：startTime="2025-11-01 10:00:00", endTime="2025-11-30 10:27:01"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：archiveStartTime="2025-11-01 10:00:00", archiveEndTime="2025-11-30 10:00:00",
     *        afterArchiveStart="2025-11-30 10:00:00", afterArchiveEnd="2025-11-30 10:27:01"
     *
     * 示例2.2：查询历史数据（完全在归档时间之前，非整点开始）
     *   输入：startTime="2025-11-01 10:10:00", endTime="2025-11-30 10:27:01"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：beforArchiveStart="2025-11-01 10:10:00", beforArchiveEnd="2025-11-01 11:00:00",
     *        archiveStartTime="2025-11-01 11:00:00", archiveEndTime="2025-11-30 10:00:00",
     *        afterArchiveStart="2025-11-30 10:00:00", afterArchiveEnd="2025-11-30 10:27:01"
     *
     * 示例2.3：查询历史数据（完全在归档时间之前，查询区间太短，不包含有效归档区间）
     *   输入：startTime="2025-11-01 10:30:00", endTime="2025-11-01 10:45:00"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：beforArchiveStart="2025-11-01 10:30:00", beforArchiveEnd="2025-11-01 10:45:00",
     *        archiveStartTime=null, archiveEndTime=null, afterArchiveStart=null, afterArchiveEnd=null
     *
     * 示例2.4：查询历史数据（开始非整点，结束为同小时 59:59，且早于归档点）
     *   输入：startTime="2025-12-13 01:00:20", endTime="2025-12-13 02:59:59"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：beforArchiveStart="2025-12-13 01:00:20", beforArchiveEnd="2025-12-13 02:00:00",
     *        archiveStartTime="2025-12-13 02:00:00", archiveEndTime="2025-12-13 02:59:59",
     *        afterArchiveStart=null, afterArchiveEnd=null
     *
     * 示例3：查询跨越归档时间点的数据
     *   输入：startTime="2025-12-12 10:00:00", endTime="2025-12-13 02:00:00"
     *   归档时间点：2025-12-12 15:59:59
     *   返回：archiveStartTime="2025-12-12 10:00:00", archiveEndTime="2025-12-12 15:59:59",
     *        afterArchiveStart="2025-12-12 16:00:00", afterArchiveEnd="2025-12-13 02:00:00"
     * </pre>
     *
     * @param startTime 查询开始时间（UTC 字符串，格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime   查询结束时间（UTC 字符串，格式：yyyy-MM-dd HH:mm:ss）
     * @return ArchiveTimeDto 分段后的时间信息；如果开始时间晚于结束时间则返回 null
     */
    public static ArchiveTimeDto getSegmentArchiveTime(String startTime, String endTime) {
        int defaultOffsetSeconds = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000;
        return getSegmentArchiveTime(startTime, endTime, defaultOffsetSeconds);
    }

    /**
     * 带时区偏移量的重载
     *
     * <p>用于明确指定"客户时区"，以计算该时区下的归档边界。</p>
     *
     * @param startTime             查询开始时间（UTC 字符串，格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime               查询结束时间（UTC 字符串，格式：yyyy-MM-dd HH:mm:ss）
     * @param timeZoneOffsetSeconds 客户时区与 0 时区（UTC）的时差，单位秒，例如：东6区传 21600
     * @return ArchiveTimeDto
     */
    public static ArchiveTimeDto getSegmentArchiveTime(String startTime, String endTime, int timeZoneOffsetSeconds) {
        Date archiveDateUtc = calculateArchiveBoundaryUtc(timeZoneOffsetSeconds);
        return getSegmentArchiveTimeInternal(startTime, endTime, archiveDateUtc);
    }

    // ========== 归档边界计算 ==========

    /**
     * 计算归档边界（客户时区"昨天 15:59:59"对应的 UTC 时间）。
     *
     * @param timeZoneOffsetSeconds 客户时区与 UTC 的时差（秒）
     * @return 归档边界对应的 UTC 时间（Date）
     */
    private static Date calculateArchiveBoundaryUtc(int timeZoneOffsetSeconds) {
        long nowUtcMillis = System.currentTimeMillis();
        // 1. 将当前 UTC 时间换算到"客户本地时间轴"：localMillis = utc + offset
        long localNowMillis = nowUtcMillis + timeZoneOffsetSeconds * 1000L;

        // 2. 在"本地时间轴"上取昨天 15:59:59
        Calendar localCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        localCal.setTimeInMillis(localNowMillis);
        localCal.add(Calendar.DATE, -1);
        localCal.set(Calendar.HOUR_OF_DAY, ARCHIVE_HOUR);
        localCal.set(Calendar.MINUTE, ARCHIVE_MINUTE);
        localCal.set(Calendar.SECOND, ARCHIVE_SECOND);
        localCal.set(Calendar.MILLISECOND, 0);
        long localArchiveMillis = localCal.getTimeInMillis();

        // 3. 再把本地时间轴上的时间点换回 UTC：utc = local - offset
        long utcArchiveMillis = localArchiveMillis - timeZoneOffsetSeconds * 1000L;
        return new Date(utcArchiveMillis);
    }

    // ========== 核心分段逻辑 ==========

    /**
     * 内部实现方法，核心分段逻辑统一放在这里，通过传入的 archiveDate 控制归档边界（UTC 时间）。
     */
    private static ArchiveTimeDto getSegmentArchiveTimeInternal(String startTime, String endTime, Date archiveDate) {
        ArchiveTimeDto timeDto = new ArchiveTimeDto();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
            Date startDate = DateTimeUtil.StringToDateTime(startTime);
            Date endDate = DateTimeUtil.StringToDateTime(endTime);

            // 时间顺序验证：开始时间不能晚于结束时间
            if (startDate.after(endDate)) {
                System.err.println("错误：开始时间不能晚于结束时间");
                return null;
            }

            // 根据查询区间与归档边界的关系，分三种情况处理
            if (startDate.after(archiveDate)) {
                // 情况1：完全在归档时间之后
                handleAfterArchive(timeDto, startDate, endDate, sdf);
            } else if (endDate.before(archiveDate) || endDate.getTime() == archiveDate.getTime()) {
                // 情况2：完全在归档时间之前或等于归档时间
                handleBeforeArchive(timeDto, startDate, endDate, archiveDate, sdf);
            } else {
                // 情况3：跨越归档时间点
                handleCrossArchive(timeDto, startDate, endDate, archiveDate, sdf);
            }

            return timeDto;

        } catch (Exception e) {
            System.err.println("处理归档时间分段异常: " + e.getMessage());
            return new ArchiveTimeDto();
        }
    }

    /**
     * 情况1：查询区间完全在归档时间之后
     */
    private static void handleAfterArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate, SimpleDateFormat sdf) {
        timeDto.setAfterArchiveStart(sdf.format(startDate));
        timeDto.setAfterArchiveEnd(sdf.format(endDate));
    }

    /**
     * 情况2：查询区间完全在归档时间之前或等于归档时间
     */
    private static void handleBeforeArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate, Date archiveDate, SimpleDateFormat sdf) {
        Calendar calendar = Calendar.getInstance();
        String archiveStartTimeStr = calculateArchiveStartTime(timeDto, startDate, endDate, calendar, sdf);

        // 设置归档开始时间
        if (archiveStartTimeStr == null) {
            timeDto.setArchiveStartTime(null);
            timeDto.setArchiveEndTime(null);
        } else {
            timeDto.setArchiveStartTime(archiveStartTimeStr);
            String archiveEndTimeStr = calculateArchiveEndTime(timeDto, startDate, endDate, archiveDate, archiveStartTimeStr, calendar, sdf);
            timeDto.setArchiveEndTime(archiveEndTimeStr);
        }
    }

    /**
     * 情况3：查询区间跨越归档时间点
     */
    private static void handleCrossArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate, Date archiveDate, SimpleDateFormat sdf) {
        Calendar calendar = Calendar.getInstance();
        String archiveStartTimeStr = calculateArchiveStartTime(timeDto, startDate, archiveDate, calendar, sdf);
        timeDto.setArchiveStartTime(archiveStartTimeStr);

        // 设置归档结束时间：归档时间点（昨天的15:59:59）
        String archiveEndTimeStr = null;
        if (archiveStartTimeStr != null) {
            Calendar archiveCal = Calendar.getInstance();
            archiveCal.setTime(archiveDate);
            archiveEndTimeStr = sdf.format(archiveCal.getTime());
        }
        timeDto.setArchiveEndTime(archiveEndTimeStr);

        // 设置归档后实时区间：从归档时间的下一秒开始，到查询结束时间
        Calendar archiveCal = Calendar.getInstance();
        archiveCal.setTime(archiveDate);
        archiveCal.add(Calendar.SECOND, 1);
        timeDto.setAfterArchiveStart(sdf.format(archiveCal.getTime()));
        timeDto.setAfterArchiveEnd(sdf.format(endDate));
    }

    // ========== 辅助方法：计算归档开始时间 ==========

    /**
     * 计算归档开始时间（处理开始时间是否为整点的逻辑）
     *
     * @param timeDto     结果对象
     * @param startDate   开始时间
     * @param compareDate 用于比较的日期（在情况2中是endDate，在情况3中是archiveDate）
     * @param calendar    日历对象（可复用）
     * @param sdf         日期格式化器
     * @return 归档开始时间字符串，如果归档区间为空则返回null
     */
    private static String calculateArchiveStartTime(ArchiveTimeDto timeDto, Date startDate, Date compareDate,
                                                    Calendar calendar, SimpleDateFormat sdf) {
        calendar.setTime(startDate);
        int startMinute = calendar.get(Calendar.MINUTE);
        int startSecond = calendar.get(Calendar.SECOND);

        if (isWholeHour(startMinute, startSecond)) {
            // 开始时间是整点，归档开始时间就是开始时间
            return sdf.format(startDate);
        } else {
            // 开始时间不是整点，需要设置beforArchiveStart
            timeDto.setBeforArchiveStart(sdf.format(startDate));
            Date nextHourStartDate = getNextWholeHour(calendar);
            String nextHourStartStr = sdf.format(nextHourStartDate);

            // 检查下一个整点是否超过比较日期
            if (nextHourStartDate.after(compareDate)) {
                // 下一个整点已经超过比较日期，整个查询区间都在开始时间到比较日期之间
                timeDto.setBeforArchiveEnd(sdf.format(compareDate));
                return null; // 归档区间为空
            } else {
                // 下一个整点 <= 比较日期，beforArchiveEnd 是下一个整点
                timeDto.setBeforArchiveEnd(nextHourStartStr);
                return nextHourStartStr; // 归档开始时间从下一个整点开始
            }
        }
    }

    // ========== 辅助方法：计算归档结束时间 ==========

    /**
     * 计算归档结束时间（情况2专用）
     */
    private static String calculateArchiveEndTime(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                  Date archiveDate, String archiveStartTimeStr,
                                                  Calendar calendar, SimpleDateFormat sdf) {
        if (endDate.getTime() == archiveDate.getTime()) {
            // 子情况2.1：结束时间等于归档时间点
            return handleEndTimeEqualsArchive(timeDto, startDate, endDate, archiveStartTimeStr, sdf);
        } else {
            // 子情况2.2：结束时间小于归档时间点
            return handleEndTimeBeforeArchive(timeDto, startDate, endDate, archiveDate, archiveStartTimeStr, calendar, sdf);
        }
    }

    /**
     * 处理结束时间等于归档时间点的情况
     */
    private static String handleEndTimeEqualsArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                     String archiveStartTimeStr, SimpleDateFormat sdf) {
        String archiveEndTimeStr = sdf.format(endDate);
        // 检查归档开始时间是否等于归档结束时间（归档区间为空）
        if (archiveStartTimeStr != null && archiveStartTimeStr.equals(archiveEndTimeStr)) {
            moveToBeforeArchive(timeDto, startDate, endDate, sdf);
            return null;
        }
        return archiveEndTimeStr;
    }

    /**
     * 处理结束时间小于归档时间点的情况
     */
    private static String handleEndTimeBeforeArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                     Date archiveDate, String archiveStartTimeStr,
                                                     Calendar calendar, SimpleDateFormat sdf) {
        calendar.setTime(endDate);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);

        if (isWholeHour(minute, second)) {
            // 子情况2.2.1：结束时间正好是整点
            return handleEndTimeWholeHour(timeDto, startDate, endDate, archiveStartTimeStr, sdf);
        } else {
            // 子情况2.2.2：结束时间不是整点，需要分段处理
            return handleEndTimeNonWholeHour(timeDto, startDate, endDate, archiveDate, archiveStartTimeStr,
                    minute, second, calendar, sdf);
        }
    }

    /**
     * 处理结束时间是整点的情况
     */
    private static String handleEndTimeWholeHour(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                 String archiveStartTimeStr, SimpleDateFormat sdf) {
        String archiveEndTimeStr = sdf.format(endDate);
        // 检查归档开始时间是否等于归档结束时间（归档区间为空）
        if (archiveStartTimeStr != null && archiveStartTimeStr.equals(archiveEndTimeStr)) {
            moveToBeforeArchive(timeDto, startDate, endDate, sdf);
            return null;
        }
        return archiveEndTimeStr;
    }

    /**
     * 处理结束时间不是整点的情况
     */
    private static String handleEndTimeNonWholeHour(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                    Date archiveDate, String archiveStartTimeStr,
                                                    int minute, int second, Calendar calendar, SimpleDateFormat sdf) {
        // 计算结束时间所在小时的整点时间
        Date hourStartDate = getHourStart(calendar);
        String hourStart = sdf.format(hourStartDate);

        if (isArchiveBoundaryTime(minute, second)) {
            // 子情况2.2.2.1：结束时间是59分59秒
            return handleEndTimeAtBoundary(timeDto, startDate, endDate, archiveDate, archiveStartTimeStr,
                    hourStartDate, hourStart, sdf);
        } else {
            // 子情况2.2.2.2：结束时间在小时中间（非整点，也不是59:59）
            return handleEndTimeInMiddle(timeDto, startDate, endDate, archiveStartTimeStr,
                    hourStartDate, hourStart, sdf);
        }
    }

    /**
     * 处理结束时间是59:59的情况
     */
    private static String handleEndTimeAtBoundary(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                  Date archiveDate, String archiveStartTimeStr,
                                                  Date hourStartDate, String hourStart, SimpleDateFormat sdf) {
        Date archiveStartDate = DateTimeUtil.StringToDateTime(archiveStartTimeStr);

        if (hourStartDate.before(archiveStartDate)) {
            // 结束时间所在小时的整点 < 归档开始时间，归档区间无效
            moveToBeforeArchive(timeDto, startDate, endDate, sdf);
            return null;
        } else if (hourStartDate.equals(archiveStartDate)) {
            // 特例：结束时间 59:59 且与归档开始整点相同
            return handleEndTimeAtBoundarySameHour(timeDto, startDate, endDate, hourStart, sdf);
        } else {
            // 结束时间所在小时的整点 > 归档开始时间
            if (endDate.before(archiveDate)) {
                // 可并回归档段，避免把已归档的整小时误判为实时
                return sdf.format(endDate);
            } else {
                // 需要分段
                timeDto.setAfterArchiveStart(hourStart);
                timeDto.setAfterArchiveEnd(sdf.format(endDate));
                return hourStart;
            }
        }
    }

    /**
     * 处理结束时间是59:59且与归档开始整点相同的情况
     */
    private static String handleEndTimeAtBoundarySameHour(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                          String hourStart, SimpleDateFormat sdf) {
        if (timeDto.getBeforArchiveStart() == null) {
            // 开始时间是整点：整段归档，不拆 after
            timeDto.setAfterArchiveStart(null);
            timeDto.setAfterArchiveEnd(null);
            return sdf.format(endDate);
        } else {
            // 开始时间非整点：起始到整点放 befor，整点到 59:59 归档
            timeDto.setBeforArchiveEnd(hourStart);
            timeDto.setAfterArchiveStart(null);
            timeDto.setAfterArchiveEnd(null);
            return sdf.format(endDate);
        }
    }

    /**
     * 处理结束时间在小时中间的情况
     */
    private static String handleEndTimeInMiddle(ArchiveTimeDto timeDto, Date startDate, Date endDate,
                                                String archiveStartTimeStr, Date hourStartDate,
                                                String hourStart, SimpleDateFormat sdf) {
        Date archiveStartDate = DateTimeUtil.StringToDateTime(archiveStartTimeStr);

        if (hourStartDate.before(archiveStartDate)) {
            // 结束时间所在小时的整点 < 归档开始时间，归档区间无效
            moveToBeforeArchive(timeDto, startDate, endDate, sdf);
            return null;
        } else if (hourStartDate.equals(archiveStartDate)) {
            // 结束时间所在小时的整点 == 归档开始时间，归档区间为空
            moveToBeforeArchive(timeDto, startDate, endDate, sdf);
            return null;
        } else {
            // 结束时间所在小时的整点 > 归档开始时间，需要分段
            timeDto.setAfterArchiveStart(hourStart);
            timeDto.setAfterArchiveEnd(sdf.format(endDate));
            return hourStart;
        }
    }

    // ========== 辅助方法：工具方法 ==========

    /**
     * 判断是否为整点（分钟和秒都为0）
     */
    private static boolean isWholeHour(int minute, int second) {
        return minute == 0 && second == 0;
    }

    /**
     * 判断是否为归档边界时间（59:59）
     */
    private static boolean isArchiveBoundaryTime(int minute, int second) {
        return minute == ARCHIVE_MINUTE && second == ARCHIVE_SECOND;
    }

    /**
     * 获取下一个整点时间（从当前calendar的时间开始）
     */
    private static Date getNextWholeHour(Calendar calendar) {
        calendar.add(Calendar.HOUR_OF_DAY, 1);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    /**
     * 获取当前时间所在小时的整点时间（不改变calendar的原始时间）
     */
    private static Date getHourStart(Calendar calendar) {
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    /**
     * 将整个查询区间移动到 beforArchiveStart/beforArchiveEnd（归档区间为空时使用）
     */
    private static void moveToBeforeArchive(ArchiveTimeDto timeDto, Date startDate, Date endDate, SimpleDateFormat sdf) {
        if (timeDto.getBeforArchiveStart() == null) {
            // 如果开始时间是整点，需要设置 beforArchiveStart
            timeDto.setBeforArchiveStart(sdf.format(startDate));
        }
        timeDto.setBeforArchiveEnd(sdf.format(endDate));
        // 归档区间设为 null
        timeDto.setArchiveStartTime(null);
    }

    // ========== 测试方法 ==========

    public static void main(String[] args) {
        // 实时 + 归档 + 实时
        // 归档+实时
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:00:00", "2025-11-30 10:27:01"));
        // 归档
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-13 01:00:00", "2025-12-13 02:00:00"));
        // 实时
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-13 01:10:00", "2025-12-13 02:00:00"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:30:00", "2025-11-01 10:45:00"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:00:00", "2025-11-01 10:15:00"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:30:00", "2025-11-01 11:15:00"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:00:59", "2025-11-01 11:00:00"));
        // 实时 + 归档+ 实时
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:00:59", "2025-11-01 12:59:59"));
        // 归档 + 实时
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-01 10:00:00", "2025-11-01 12:00:59"));
        // 实时边界
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-14 16:00:00", "2025-12-15 01:00:00"));
        // 完全查归档
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-13 00:00:00", "2025-12-14 15:59:59"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-14 13:00:00", "2025-12-14 13:59:58"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-12-13 01:00:00", "2025-12-13 02:00:00"));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-30 18:00:00", "2025-12-31 17:59:59", 21600));
        System.out.println(ArchiveTimeUtils.getSegmentArchiveTime("2025-11-30 18:00:00", "2025-12-31 17:59:59"));
    }
}
