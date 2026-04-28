package com.swd.ljdw.location.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaStatisticsV2Vo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.entity.po.Position;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xJh
 * @since  2025/12/10
 * 行程分段工具
 **/
@Slf4j
public class TrackSegmentService {

    /**
     * 基于 handleTrackPosition 返回的有序列表进行行程划分
     *
     * @param trackPositions handleTrackPosition 的返回值
     * @param carDto         车辆信息
     * @return 划分好的行程列表
     */
    public static List<DistanceStaResV2Dto> segmentTrack(List<Position> trackPositions, CarDto carDto) {

        if (trackPositions.size()<=1) {
            return Collections.emptyList();
        }

        // 1. 分组：将连续状态相同的点聚合
        List<List<Position>> groups = groupPositions(trackPositions);

        // 2. 构建行程片段
        List<DistanceStaResV2Dto> segments = new ArrayList<>();
        int index = 1;

        /**
         * R12L-F -430336	行驶	2025-09-18 08:00:08	2025-09-18 08:00:08	0.00	0秒	0.00	0.00
         * R12L-F -430336	停留	2025-09-18 08:00:08	2025-09-18 08:24:03	0.00	23分55秒	0.00	5.00
         * 会有这样的情况 第一个点是驾驶点，后续的10个点是一个静止片段。（因为静止片段的开始时间复用了上一个运动点的点位时间，
         * 就会导致第一个片段是一个行驶片段，但是开始和结束时间都是一样的需要把它去掉同时保留里程）
         *
         * 或者说静止片段前后产生了一个运动点 也是同样情况
         */
        //用于暂存无法成段的“单点行驶”数据（防止里程丢失，暂时未使用）
//        List<Position> orphanDrivePoints = new ArrayList<>();
        // 用于暂存因“单点行驶”而被跳过的片段的里程
        int pendingMileage = 0;
        int groupSize = groups.size();

        for (int i = 0; i < groupSize; i++) {
            List<Position> group = groups.get(i);
            // 通过枚举判断当前组类型
            TrackSegmentStatus status = TrackSegmentStatus.of(group.get(0).getIsStop());

            // 如果是【行驶】且【只有1个点】，视为无效行驶（噪点）
//            if (status == TrackSegmentStatus.DRIVE && group.size() <= 1) {
//                // 将这个点暂存，下次遇到停留时，加到停留里去
//                orphanDrivePoints.addAll(group);
//                continue; // 跳过本次循环，不生成片段
//            }
            if (status == TrackSegmentStatus.DRIVE && group.size() <= 1) {
                // 取出该点的里程
                Integer mile = group.get(0).getSignalMile();
                if (mile != null) {
                    // 【累加里程】：暂时存起来，不生成片段
                    pendingMileage += mile;
                }
                // 跳过本次循环，不生成片段，也不把点加到别人头上
                continue;
            }

            DistanceStaResV2Dto segment;
            if (status == TrackSegmentStatus.STOP) {
                segment = buildStopSegment(groups, i, index++, status);
                //  【回补里程】：如果有暂存的里程，加到下一个静止片段里
                // 此时：点位没变（时间没变），但里程数值增加了，补齐了之前的亏空
                if (pendingMileage > 0) {
                    int originalMileage = segment.getMileage() != null ? segment.getMileage() : 0;
                    segment.setMileage(originalMileage + pendingMileage);

                    // 清空暂存，防止重复累加
                    pendingMileage = 0;
                }
            } else {
                segment = buildDriveSegment(group, index++, status);
            }



            // 填充通用基础信息
            segment.setMachineName(carDto.getMachineName());
            segment.setCarId(carDto.getCarId());
            segments.add(segment);
        }
//        int diushilic=0;
//        for (Position orphanDrivePoint : orphanDrivePoints) {
//            diushilic+=orphanDrivePoint.getSignalMile()!=null?orphanDrivePoint.getSignalMile():0;
//        }
//       log.info("单点行驶片段里程总和:{}",diushilic);

        // 兜底：如果循环结束还有 pendingMileage（例如最后一个点是单点行驶），就加到最后一个片段里
        if (pendingMileage > 0 && !segments.isEmpty()) {
            DistanceStaResV2Dto lastSegment = segments.get(segments.size() - 1);
            int originalMileage = lastSegment.getMileage() != null ? lastSegment.getMileage() : 0;
            lastSegment.setMileage(originalMileage + pendingMileage);
        }
        return segments;
    }

    /**
     * 分页查询工具方法 (返回 MyBatis-Plus Page 对象)
     *
     * @param allSegments 所有的行程片段
     * @param status      状态筛选 (枚举类型)，传 null 则不过滤
     * @param driveTime   最小行驶时长筛选分钟
     * @param minMileage  最小里程筛选 (米)
     * @param pageIndex   当前页码 (1开始)
     * @param pageSize    每页条数
     * @return 分页结果对象 (Page)
     */
    public static Page<DistanceStaResV2Dto> queryPage(List<DistanceStaResV2Dto> allSegments, TrackSegmentStatus status, Integer driveTime, Integer minMileage, int pageIndex, int pageSize) {

        if (CollUtil.isEmpty(allSegments)) {
            Page<DistanceStaResV2Dto> page = new Page<>(pageIndex, pageSize);
            page.setTotal(0);
            page.setRecords(Collections.emptyList());
            return page;
        }

        if (driveTime != null) {
            driveTime = driveTime * 60;
        }

        Integer finalDriveTime = driveTime;
        List<DistanceStaResV2Dto> filtered = allSegments.stream()
                .filter(seg -> ObjectUtil.isEmpty(status) || status.equals(seg.getStatus()))
                .filter(seg -> finalDriveTime == null || (seg.getDurationSeconds() != null && seg.getDurationSeconds() >= finalDriveTime))
                .filter(seg -> minMileage == null || (seg.getMileage() != null && seg.getMileage() >= minMileage))
                .collect(Collectors.toList());

        int total = filtered.size();

        // pageIndex = -1 时返回全部数据
        if (pageIndex == -1) {
            Page<DistanceStaResV2Dto> page = new Page<>(1, total);
            page.setTotal(total);
            page.setRecords(filtered);
            return page;
        }

        Page<DistanceStaResV2Dto> page = new Page<>(pageIndex, pageSize);
        page.setTotal(total);

        if (pageIndex < 1) {
            pageIndex = 1;
        }
        int fromIndex = (pageIndex - 1) * pageSize;

        List<DistanceStaResV2Dto> pageRecords;
        if (fromIndex >= total) {
            pageRecords = Collections.emptyList();
        } else {
            int toIndex = Math.min(fromIndex + pageSize, total);
            pageRecords = filtered.subList(fromIndex, toIndex);
        }

        page.setRecords(pageRecords);
        return page;
    }

    /**
     * 计算行程列表的统计数据
     *
     * @param segments 行程片段列表
     * @return 统计结果对象
     */
    public static DistanceStaStatisticsV2Vo calculateStatistics(List<DistanceStaResV2Dto> segments) {
        DistanceStaStatisticsV2Vo stats = new DistanceStaStatisticsV2Vo()
                .setTotalMileage(0)
                .setRunCount(0)
                .setRunTime(0L)
                .setStopTime(0L)
                .setStopCount(0);

        if (CollUtil.isEmpty(segments)) {
            return stats;
        }

        Integer totalMileage = 0;
        long totalDriveDuration = 0L;
        long totalStopDuration = 0L;
        int driveCount = 0;
        int stopCount = 0;

        for (DistanceStaResV2Dto segment : segments) {

            if (segment.getMileage() != null) {
                totalMileage += segment.getMileage();
            }

            long duration = segment.getDurationSeconds() != null ? segment.getDurationSeconds() : 0L;

            if (TrackSegmentStatus.STOP == segment.getStatus()) {
                // === 停留 ===
                stopCount++;
                totalStopDuration += duration;
            } else {
                // === 行驶 ===
                driveCount++;
                totalDriveDuration += duration;
            }
        }

        stats.setTotalMileage(totalMileage);

        stats.setRunTime(totalDriveDuration);
        stats.setStopTime(totalStopDuration);

        stats.setRunCount(driveCount);
        stats.setStopCount(stopCount);
        return stats;
    }
    /**
     * 将点位列表按状态分组
     */
//    private static List<List<Position>> groupPositions(List<Position> positions) {
//        List<List<Position>> groups = new ArrayList<>();
//        List<Position> currentGroup = new ArrayList<>();
//
//        // 初始状态
//        boolean lastIsStop = Boolean.TRUE.equals(positions.get(0).getIsStop());
//
//        for (Position p : positions) {
//            boolean currentIsStop = Boolean.TRUE.equals(p.getIsStop());
//            // 状态切换检测
//            if (currentIsStop != lastIsStop) {
//                groups.add(new ArrayList<>(currentGroup));
//                currentGroup.clear();
//                lastIsStop = currentIsStop;
//            }
//            currentGroup.add(p);
//        }
//        groups.add(currentGroup); // 添加最后一组
//        return groups;
//    }

    /**
     * 在生成轨迹处保留停留点，需要过滤掉无效的停留点（即实际上不生成停止点的连续停留点为）
     * 在生成轨迹的方法（如果连续停留点不满足持续三分钟，是不会生成片段的）
     * @param positions
     * @return
     */
    private static List<List<Position>> groupPositions(List<Position> positions) {
        List<List<Position>> tempGroups = new ArrayList<>();
        List<Position> currentGroup = new ArrayList<>();

        boolean lastIsStop = Boolean.TRUE.equals(positions.get(0).getIsStop());
        boolean hasRealStopTime = false;

        for (Position p : positions) {
            boolean currentIsStop = Boolean.TRUE.equals(p.getIsStop());

            if (currentIsStop != lastIsStop) {
                if (!currentGroup.isEmpty()) {
                    if (lastIsStop) {
                        // 停留段：标记是否有效
                        if (hasRealStopTime) {
                            tempGroups.add(new ArrayList<>(currentGroup));
                        }
                        // 无效停留段直接丢弃，不加入
                    } else {
                        // 行驶段直接加入
                        tempGroups.add(new ArrayList<>(currentGroup));
                    }
                }
                currentGroup.clear();
                hasRealStopTime = false;
                lastIsStop = currentIsStop;
            }

            currentGroup.add(p);
            if (currentIsStop && p.getRealStopTime() != null && p.getRealStopTime() > 0) {
                hasRealStopTime = true;
            }
        }

        // 最后一组
        if (!lastIsStop || hasRealStopTime) {
            tempGroups.add(currentGroup);
        }

        // 合并相邻的行驶段
        List<List<Position>> validGroups = new ArrayList<>();
        for (List<Position> group : tempGroups) {
            boolean isStopGroup = !group.isEmpty() && Boolean.TRUE.equals(group.get(0).getIsStop());

            if (!isStopGroup && !validGroups.isEmpty()) {
                List<Position> lastGroup = validGroups.get(validGroups.size() - 1);
                boolean lastIsStopGroup = !lastGroup.isEmpty() && Boolean.TRUE.equals(lastGroup.get(0).getIsStop());

                if (!lastIsStopGroup) {
                    // 上一组也是行驶段，合并
                    lastGroup.addAll(group);
                    continue;
                }
            }
            validGroups.add(group);
        }

        return validGroups;
    }


    /**
     * 构建停留片段 (包含特殊的时间/位置扩展逻辑)
     */
    private static DistanceStaResV2Dto buildStopSegment(List<List<Position>> groups, int groupIndex, int segmentIndex, TrackSegmentStatus status) {
        List<Position> currentGroup = groups.get(groupIndex);
        DistanceStaResV2Dto segment = new DistanceStaResV2Dto();
//        segment.setIndex(segmentIndex);
        segment.setStatus(status);
        segment.setIsStop(status.isStop());

        // 确定开始位置点：取前一组(行驶)的最后一个点，若无则取本组第一个
        Position startPosObj = (groupIndex > 0)
                ? getLastItem(groups.get(groupIndex - 1))
                : currentGroup.get(0);

        // 确定结束位置点：取后一组(行驶)的第一个点，若无则取本组最后一个
        Position endPosObj = (groupIndex < groups.size() - 1)
                ? groups.get(groupIndex + 1).get(0)
                : getLastItem(currentGroup);

        fillTimeAndLocation(segment, startPosObj, endPosObj);

        // 停留里程：取组内第一个点的 signalMile
        Integer mile = currentGroup.get(0).getSignalMile();
        if (mile != null){
            segment.setMileage(mile);
        }else {
            segment.setMileage(0);
        }

        // 计算速度统计 (虽然停留通常为0，但逻辑保持一致)
        fillSpeedStats(segment, currentGroup);

        return segment;
    }

    /**
     * 构建行驶片段
     */
    private static DistanceStaResV2Dto buildDriveSegment(List<Position> group, int segmentIndex, TrackSegmentStatus status) {
        DistanceStaResV2Dto segment = new DistanceStaResV2Dto();
//        segment.setIndex(segmentIndex);
        segment.setStatus(status);
        segment.setIsStop(status.isStop());

        // 直接取首尾
        fillTimeAndLocation(segment, group.get(0), getLastItem(group));

        // 行驶里程：累加所有点
        Integer totalSignalMile = group.stream()
                .mapToInt(p -> p.getSignalMile() != null ? p.getSignalMile() : 0)
                .sum();
        segment.setMileage(totalSignalMile);

        // 计算速度统计
        fillSpeedStats(segment, group);

        return segment;
    }

    /**
     * 统一填充时间与位置信息
     */
    private static void fillTimeAndLocation(DistanceStaResV2Dto segment, Position startPos, Position endPos) {
        segment.setStartTime(startPos.getPointDt());
        segment.setStartLat(startPos.getLat());
        segment.setStartLon(startPos.getLon());
        segment.setStartLatC(startPos.getLatc());
        segment.setStartLonC(startPos.getLonc());

        segment.setEndTime(endPos.getPointDt());

        segment.setEndLat(endPos.getLat());
        segment.setEndLon(endPos.getLon());
        segment.setEndLatC(endPos.getLatc());
        segment.setEndLonC(endPos.getLonc());
        segment.setDurationSeconds(calculateDurationSeconds(segment.getStartTime(), segment.getEndTime()));

        // 调试使用
        //  segment.setDuration(calculateDurationStr(segment.getStartTime(), segment.getEndTime()));
        // segment.setStartLocation(formatLocationStr(startPos));
        // segment.setEndLocation(formatLocationStr(endPos));
    }

    /**
     * 统一计算速度统计 (最大速度、平均速度)
     */
    private static void fillSpeedStats(DistanceStaResV2Dto segment, List<Position> group) {
        // Max Speed
        double maxSpeed = 0;
        for (Position p : group) {
            if (p.getSpeed() != null && p.getSpeed() > maxSpeed) {
                maxSpeed = p.getSpeed();
            }
        }
        segment.setMaxSpeed(maxSpeed);
        // km/h -> m/h
        segment.setMaxSpeedPc(NumberUtil.round(maxSpeed * 1000, 2).doubleValue());

        long durationMs = DateUtil.between(DateUtil.parse(segment.getStartTime()), DateUtil.parse(segment.getEndTime()), DateUnit.MS);
        double hours = durationMs / (1000.0 * 3600.0);

        double avgSpeedKmh = 0.0;
        if (hours > 0.0001) {
            // mileage 是米，先转 km 再除以小时
            avgSpeedKmh = (segment.getMileage() / 1000.0) / hours;
        }
        double avgSpeed = NumberUtil.round(avgSpeedKmh, 2).doubleValue();
        segment.setAverageSpeed(avgSpeed);
        // km/h -> m/h
        segment.setAverageSpeedPc(NumberUtil.round(avgSpeed * 1000, 2).doubleValue());
    }


    private static Position getLastItem(List<Position> list) {
        return list.get(list.size() - 1);
    }

    private static String formatLocationStr(Position p) {
        if (p == null) return "";
        return p.getLon() + "," + p.getLat();
    }

    private static String calculateDurationStr(String start, String end) {
        if (start == null || end == null){
            return "0秒";
        }
        long ms = DateUtil.between(DateUtil.parse(start), DateUtil.parse(end), DateUnit.MS);
        long seconds = ms / 1000;

        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0){
            sb.append(hours).append("时");
        }
        if (minutes > 0){
            sb.append(minutes).append("分");
        }
        if (secs > 0 || sb.length() == 0){
            sb.append(secs).append("秒");
        }
        return sb.toString();
    }

    private static long calculateDurationSeconds(String start, String end) {
        if (start == null || end == null) return 0;
        long ms = DateUtil.between(DateUtil.parse(start), DateUtil.parse(end), DateUnit.MS);
        return ms / 1000;
    }
}