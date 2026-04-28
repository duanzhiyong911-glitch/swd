package com.swd.ljdw.location.util;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.location.constant.FuelTankTypeEnum;
import com.swd.ljdw.location.consumer.util.PositionUtil;
import com.swd.ljdw.location.entity.dto.business.OilVolumeRes;
import com.swd.ljdw.location.entity.dto.business.OilVolumeResV2;
import com.swd.ljdw.location.entity.dto.third.OilDTO;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OilStatisticsHandler {


    private final ThreadPoolExecutor oilAnalysisThreadPool;

    public OilVolumeResV2 getRefuelingIntervalV3(List<Position> trackPositions, CarDto car, Integer fuelTankType) {
        if (CollectionUtils.isEmpty(trackPositions) || trackPositions.size() < 3) {
            return new OilVolumeResV2();
        }
        // 油量统计数据
        List<OilVolumeAnalysisVO> oilEfficientPointSta = new ArrayList<>();

        List<OilVolumeAnalysisVO> trackPositionsOilList = posToOilVolumeAnalysisVo(trackPositions, car, fuelTankType);

        if (CollectionUtils.isEmpty(trackPositionsOilList)) {
            return new OilVolumeResV2();
        }

        OilVolumeAnalysisVO curOilVolume = trackPositionsOilList.get(0);
        oilEfficientPointSta.add(curOilVolume);

        OilVolumeAnalysisVO ergodicCurOilDto = null;

        int skipIndex = 0;
        int size = trackPositionsOilList.size();

        for (int i = 1; i < size; i += skipIndex + 1) {
            skipIndex = 0;
            ergodicCurOilDto = trackPositionsOilList.get(i);
            // 遍历点与当前油量值一样则遍历点A为过滤点,更新当前油量对象
            if (ergodicCurOilDto.getOil().compareTo(curOilVolume.getOil()) == 0) {
                log.debug("【相等过滤】遍历点油量：{}，当前油量值：{}", ergodicCurOilDto.getOil(), curOilVolume.getOil());
                curOilVolume = trackPositionsOilList.get(i);
                continue;
            }
            // 遍历点油量 > 当前油量值
            if (ergodicCurOilDto.getOil() > curOilVolume.getOil()) {

                // 判断后续点是否改变，改变则返回开始改变油量点索引
                int j = checkAfterFilter(trackPositionsOilList, ergodicCurOilDto, i);
                // 判断变化点是否等于当前油量，如果等于则跳过
                if (trackPositionsOilList.get(j).getOil().compareTo(curOilVolume.getOil()) == 0) {
                    curOilVolume = trackPositionsOilList.get(j);
                    skipIndex = j - i;
                    continue;
                }

                // 检查油量是否递增
                boolean increaseFlag = checkOilIncrement(trackPositionsOilList, i, curOilVolume);
                // 递增
                if (increaseFlag) {
                    ArrayList<OilVolumeAnalysisVO> refuelRes = new ArrayList<>();
                    OilVolumeAnalysisVO oilVolumeAnalysis = new OilVolumeAnalysisVO();
                    BeanUtils.copyProperties(curOilVolume, oilVolumeAnalysis);
                    oilVolumeAnalysis.setType(0);
                    refuelRes.add(oilVolumeAnalysis);

                    // 开始加油点
                    OilVolumeAnalysisVO startOilDTO = curOilVolume;
                    // 获取当前点前一个点A1
                    if (i - 1 >= 1) {
                        OilVolumeAnalysisVO oilVolume = trackPositionsOilList.get(i - 1);
                        startOilDTO = oilVolume;
                    }
                    // 取遍历点前一个点A1点开始取25分钟内的所有点
                    List<OilVolumeAnalysisVO> conformToPoints = getOilVolumesByTime(trackPositionsOilList, startOilDTO.getPointDt());
                    if (CollectionUtils.isEmpty(conformToPoints)) {
                        continue;
                    }
                    // 获取选中点最大油量点
                    OilVolumeAnalysisVO maxOilDTO = conformToPoints.stream().max(Comparator.comparingDouble(OilVolumeAnalysisVO::getOil)).orElseGet(null);

                    // A1与B之间的所有点都需要归档
                    if (Objects.nonNull(maxOilDTO)) {
                        // 获取开始加油点索引
                        int startRefuelIndex = trackPositionsOilList.indexOf(startOilDTO);
                        int maxOilIndex = trackPositionsOilList.indexOf(maxOilDTO);

                        // 跳过所有加油点，获取最后加油点索引
                        skipIndex = maxOilIndex - i;

                        // 截取所有加油点
                        List<OilVolumeAnalysisVO> archiveCollection = trackPositionsOilList.subList(startRefuelIndex, maxOilIndex + 1);
                        // 把所有截取出的有量统计点设置为加油点
                        List<OilVolumeAnalysisVO> collect = archiveCollection.stream().map(item -> item.setType(0)).collect(Collectors.toList());
                        refuelRes.addAll(collect);
                        // 将加油点放入加油统计集合
                        oilEfficientPointSta.addAll(refuelRes);
                        // 当前油量更新为最大油量B点油量值
                        curOilVolume = maxOilDTO;
                        continue;
                    }
                }
            }

            // 遍历点油量A < 当前油量值
            if (ergodicCurOilDto.getOil() < curOilVolume.getOil()) {

                // 下降开始点
                OilVolumeAnalysisVO beginToDrop = new OilVolumeAnalysisVO();
                BeanUtils.copyProperties(curOilVolume, beginToDrop);

                // 下降点
                OilVolumeAnalysisVO toDrop = new OilVolumeAnalysisVO();
                BeanUtils.copyProperties(trackPositionsOilList.get(i), toDrop);

                // 判断后续点是否改变，改变则返回开始改变油量点索引
                int j = checkAfterFilter(trackPositionsOilList, ergodicCurOilDto, i);
                // 判断变化点是否等于当前油量，如果等于则跳过
                if (trackPositionsOilList.get(j).getOil().compareTo(curOilVolume.getOil()) == 0) {
                    curOilVolume = trackPositionsOilList.get(j);
                    skipIndex = j - i;
                    continue;
                }

                // 结束下降点
                OilVolumeAnalysisVO endtoDrop = new OilVolumeAnalysisVO();
                BeanUtils.copyProperties(trackPositionsOilList.get(j), endtoDrop);

                // 判断变化点是否大于下降点，如果大于则需要将 开始下降点和下降点设置为下降类型，并放入油量统计集合中，最后需要更新当前油量值
                if (trackPositionsOilList.get(j).getOil().compareTo(toDrop.getOil()) > 0) {
                    //  下降开始点
                    beginToDrop.setType(1);
                    // 下降点
                    toDrop.setType(1);
                    List<OilVolumeAnalysisVO> stealOil = new ArrayList<>();
                    stealOil.add(beginToDrop);
                    stealOil.add(toDrop);

                    oilEfficientPointSta.addAll(stealOil);
                    curOilVolume = toDrop;
                    // 减2是为了让下次循环不会跳过j索引的遍历
                    skipIndex = j - i - 2;
                    continue;
                }
                // 如果后面又出现比上一点下降点小的点，则上一点为下降点，不做过滤，且将当前油量更新为A点的油量值
                // 判断变化点是否小于下降点，如果小于则代表后面都是下降
                if (trackPositionsOilList.get(j).getOil().compareTo(beginToDrop.getOil()) < 0) {
                    //  下降开始点
                    beginToDrop.setType(1);
                    // 下降点
                    toDrop.setType(1);
                    // 下降结束点
                    endtoDrop.setType(1);

                    List<OilVolumeAnalysisVO> stealOil = new ArrayList<>();
                    stealOil.add(beginToDrop);
                    stealOil.add(toDrop);
                    stealOil.add(endtoDrop);

                    oilEfficientPointSta.addAll(stealOil);
                    curOilVolume = endtoDrop;
                    skipIndex = j - i;
                }
            }
        }

        OilVolumeResV2 oilVolumeRes = new OilVolumeResV2();
        oilVolumeRes.setOilEfficientPointSta(oilEfficientPointSta.stream().distinct().collect(Collectors.toList()));
        return oilVolumeRes;
    }

    @NotNull
    public List<OilVolumeAnalysisVO> posToOilVolumeAnalysisVo(List<Position> trackPositions, CarDto car, Integer fuelTankType) {
        List<OilVolumeAnalysisVO> trackPositionsOilList = trackPositions.stream()
                .map(pos -> posToOilVolume(pos, null, car, fuelTankType))
                .collect(Collectors.toList());
        return trackPositionsOilList;
    }


    @NotNull
    public List<OilVolumeAnalysis> posToOilVolumeAnalysis(List<Position> trackPositions, CarDto car) {
        List<OilVolumeAnalysis> trackPositionsOilList = trackPositions.stream()
                .map(pos -> posToOilVolume(pos, null, car))
                .collect(Collectors.toList());
        return trackPositionsOilList;
    }

    private int checkAfterFilter(List<OilVolumeAnalysisVO> trackPositionsOilList, OilVolumeAnalysisVO ergodicCurOilDto, int i) {
        // 实现判断后续点是否改变的逻辑
        for (int j = i + 1; j < trackPositionsOilList.size(); j++) {
            if (trackPositionsOilList.get(j).getOil().compareTo(ergodicCurOilDto.getOil()) != 0) {
                return j;
            }
        }
        return trackPositionsOilList.size() - 1;
    }

    private List<OilVolumeAnalysisVO> getOilVolumesByTime(List<OilVolumeAnalysisVO> trackPositions, String pointDt) {
        if (CollectionUtils.isEmpty(trackPositions)) {
            return Collections.emptyList();
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
            Date startTime = sdf.parse(pointDt);

            // 将时间往后延迟 25 分钟
            Date endTime = DateUtil.offset(startTime, DateField.MINUTE, 25);

            // 从列表中筛选出时间在指定范围内的数据
            List<OilVolumeAnalysisVO> filteredList = trackPositions.stream()
                    .filter(pos -> {
                        if (StringUtil.isNotBlank(pos.getPointDt())) {
                            try {
                                Date posDate = sdf.parse(pos.getPointDt());
                                return posDate.after(startTime) && posDate.before(endTime);
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                        }
                        return false;
                    }).collect(Collectors.toList());
            return filteredList;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }


    private OilVolumeAnalysisVO posToOilVolume(Position pos, Integer type, CarDto car, Integer fuelTankType) {
        OilDTO curOilDto = ExDataUtil.autoParseToBean(pos, OilDTO.class, false);
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        try {
            long time = sdf.parse(pos.getPointDt()).getTime();
            String keyValue = ExDataUtil.getKeyValue(pos.getExData(), PositionEumDef.EXT_AUXILIARY_TANK_SWITCH);
            Integer auxSwitch = StringUtil.isNotBlank(keyValue) ? Integer.parseInt(keyValue) : PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL;
            OilVolumeAnalysisVO oilVolumeAnalysis = new OilVolumeAnalysisVO(car.getCarId(), pos.getImei(),
                    ACCUtil.getSimpleAcc(pos.getExData()) ? 1 : 0,
                    fuelTankType == 0 ? curOilDto.getOil() : curOilDto.getOil1(),
                    pos.getPointDt(),
                    pos.getSpeed(),
                    type,
                    pos.getLon(),
                    pos.getLat(),
                    pos.getLonc(),
                    pos.getLatc(),
                    time,
                    fuelTankType,
                    auxSwitch);
            return oilVolumeAnalysis;
        } catch (ParseException e) {
            log.error("油量数据转换异常", e);
            throw new RuntimeException(e);
        }
    }


    private OilVolumeAnalysis posToOilVolume(Position pos, Integer type, CarDto car) {
        OilDTO curOilDto = ExDataUtil.autoParseToBean(pos, OilDTO.class, false);
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        try {
            long time = sdf.parse(pos.getPointDt()).getTime();
            OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis(car.getCarId(), pos.getImei(),
                    ACCUtil.getSimpleAcc(pos.getExData()) ? 1 : 0,
                    curOilDto.getOil(),
                    curOilDto.getOil1(),
                    pos.getPointDt(),
                    pos.getSpeed(),
                    type,
                    pos.getLon(),
                    pos.getLat(),
                    pos.getLonc(),
                    pos.getLatc(),
                    time);
            return oilVolumeAnalysis;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 判断油量是否递增
     * 遍历点A后面两个点油量都大于当前油量
     *
     * @param trackPositions
     * @param i
     */
    private boolean checkOilIncrement(List<OilVolumeAnalysisVO> trackPositions, int i, OilVolumeAnalysisVO curOilVolume) {
        // 检查 trackPositions 是否为空或 null
        if (trackPositions == null || trackPositions.isEmpty()) {
            return false;
        }
        // 检查边界条件
        if (i + 2 > trackPositions.size() - 1) {
            return false;
        }
        // 当前遍历点
        OilVolumeAnalysisVO ergodicCurOilDto = trackPositions.get(i);
        OilVolumeAnalysisVO oilDTO1 = trackPositions.get(i + 1);
        OilVolumeAnalysisVO oilDTO2 = trackPositions.get(i + 2);

        // 判断油量是否是递增
        if (curOilVolume.getOil() < ergodicCurOilDto.getOil()
                && curOilVolume.getOil() < oilDTO1.getOil()
                && curOilVolume.getOil() < oilDTO2.getOil()) {
            // 这两个递增点的速度都 < 5
            if (oilDTO1.getSpeed() < 15 && oilDTO2.getSpeed() < 15) {
                return true;
            }
            log.warn("递增点的速度大于5！当前索引: {}, 油量: {}, 速度: {}", i, ergodicCurOilDto.getOil(), ergodicCurOilDto.getSpeed());
        }
        return false;
    }

    @NotNull
    public List<OilVolumeAnalysis> mainAndAuxiliaryTanksAreCombined(List<OilVolumeAnalysisVO> oilEfficientPointSta, List<OilVolumeAnalysisVO> oilEfficientPointSta1) {
        List<OilVolumeAnalysisVO> all = new ArrayList<>();
        all.addAll(oilEfficientPointSta);
        all.addAll(oilEfficientPointSta1);
        all.sort(Comparator.comparing(OilVolumeAnalysisVO::getPointDt));
        Integer fuelTankType = null;

        List<OilVolumeAnalysis> res = new ArrayList<>();
        OilVolumeAnalysisVO lastOil = null;
        OilVolumeAnalysisVO lastOil1 = null;
        for (int i = 0; i < all.size(); i++) {
            OilVolumeAnalysisVO curOil = all.get(i);
            if (i == 0) {
                // 主油箱
                if (curOil.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                    lastOil = all.get(i);
                    fuelTankType = FuelTankTypeEnum.MAIN_FUEL_TANK.getType();
                }
                // 副油箱
                if (curOil.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())) {
                    lastOil1 = all.get(i);
                    fuelTankType = FuelTankTypeEnum.DROP_TANKS.getType();
                }
            }
            // 当前点是主油箱点，补副油箱值
            if (curOil.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis();
                BeanUtils.copyProperties(curOil, oilVolumeAnalysis);
                oilVolumeAnalysis.setOil(curOil.getOil());
                oilVolumeAnalysis.setOil1(0.0);
                // 判断是否切换油箱
                if (!fuelTankType.equals(curOil.getFuelTankType())) {
                    lastOil1 = null;
                    fuelTankType = curOil.getFuelTankType();
                }
                if (Objects.isNull(lastOil1)) {
                    lastOil1 = getLatestOilVolume(all, i, FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
                }
                // 如果上一个点没有副油箱，或者当前点的副油箱开关是关闭状态，则不给该点补副油箱的值
                if (Objects.nonNull(lastOil1)) {
                    oilVolumeAnalysis.setOil1(lastOil1.getOil());
                }
                res.add(oilVolumeAnalysis);
            }

            // 当前点是副油箱点，补主油箱值
            if (curOil.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())) {
                OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis();
                BeanUtils.copyProperties(curOil, oilVolumeAnalysis);

                oilVolumeAnalysis.setOil1(curOil.getOil());
                oilVolumeAnalysis.setOil(0.0);

                // 判断是否切换油箱
                if (!fuelTankType.equals(curOil.getFuelTankType())) {
                    lastOil = null;
                    fuelTankType = curOil.getFuelTankType();
                }
                if (Objects.isNull(lastOil)) {
                    lastOil = getLatestOilVolume(all, i, FuelTankTypeEnum.DROP_TANKS.getType());
                }
                if (Objects.nonNull(lastOil)) {
                    oilVolumeAnalysis.setOil(lastOil.getOil());
                }
                res.add(oilVolumeAnalysis);
            }
        }
        return res;
    }

    /**
     * 去重
     *
     * @param res
     * @return
     */
    @NotNull
    public List<OilVolumeAnalysis> getOilVolumeAnalyses(List<OilVolumeAnalysis> res) {
        List<OilVolumeAnalysis> collect = new ArrayList<>(res.stream()
                .distinct()
                .collect(Collectors.toMap(
                        OilVolumeAnalysis::getPointDt, // 使用 pointDt 作为 Key
                        analysis -> analysis,          // 使用对象本身作为 Value
                        (existing, replacement) -> {
                            if (existing.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                                existing.setOil1(replacement.getOil1());
                            }
                            if (existing.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())) {
                                existing.setOil(replacement.getOil());
                            }
                            return existing;
                        }))
                .values()
                .stream()
                .sorted(Comparator.comparing(OilVolumeAnalysis::getPointDt)) // 按 pointDt 排序
                .collect(Collectors.toList()));
        return collect;
    }

    /**
     * 获取最近油量
     *
     * @param all
     * @param i
     * @param curFuelTankType
     * @return
     */
    private OilVolumeAnalysisVO getLatestOilVolume(List<OilVolumeAnalysisVO> all, int i, Integer curFuelTankType) {
        // 检查 all 是否为空
        if (all == null || all.isEmpty()) {
            return null;
        }
        int j = i;
        OilVolumeAnalysisVO lastOil = null;
        // 根据 i 的值确定循环方向
        boolean forward = i == 0;
        while (j >= 0 && j < all.size()) {
            OilVolumeAnalysisVO analysisVO = all.get(j);
            if (!analysisVO.getFuelTankType().equals(curFuelTankType)) {
                lastOil = analysisVO;
                break;
            }
            // 根据方向更新 j
            if (forward) {
                j++;
            } else {
                j--;
            }
        }
        return lastOil;
    }

    private BluetoothPosition getBluetoothLatestOilVolume(List<BluetoothPosition> all, int i, Integer curFuelTankType) {
        // 检查 all 是否为空
        if (all == null || all.isEmpty()) {
            return null;
        }
        int j = i;
        BluetoothPosition lastOil = null;
        // 根据 i 的值确定循环方向
        boolean forward = i == 0;
        while (j >= 0 && j < all.size()) {
            BluetoothPosition analysisVO = all.get(j);
            if (!analysisVO.getFuelTankType().equals(curFuelTankType)) {
                lastOil = analysisVO;
                break;
            }
            // 根据方向更新 j
            if (forward) {
                j++;
            } else {
                j--;
            }
        }
        return lastOil;
    }


    @NotNull
    public OilVolumeAnalysisRes getOilVolumeAnalyses(List<Position> newTrackPositions, CarDto car) {
        // 获取主油箱的效率点数据（主油箱的任务始终执行）
        CompletableFuture<List<OilVolumeAnalysisVO>> curOilEfficientPointStaFuture = CompletableFuture.supplyAsync(() ->
                        getRefuelingIntervalV3(newTrackPositions, car, FuelTankTypeEnum.MAIN_FUEL_TANK.getType()).getOilEfficientPointSta(),
                oilAnalysisThreadPool
        );
        // 获取副油箱的效率点数据（只有在 auxiliaryTankSwitch 为 true 时才执行）
        CompletableFuture<List<OilVolumeAnalysisVO>> curOilEfficientPointSta1Future = CompletableFuture.supplyAsync(() ->
                        getRefuelingIntervalV3(newTrackPositions, car, FuelTankTypeEnum.DROP_TANKS.getType()).getOilEfficientPointSta(),
                oilAnalysisThreadPool);
        // 等待主油箱和副油箱（如果有）任务完成
        CompletableFuture<?> allOf = CompletableFuture.allOf(curOilEfficientPointStaFuture, curOilEfficientPointSta1Future);
        try {
            // 等待所有异步任务完成
            allOf.get();
            // 获取主油箱的结果
            List<OilVolumeAnalysisVO> curOilEfficientPointSta = curOilEfficientPointStaFuture.get();
            // 获取副油箱的结果
            List<OilVolumeAnalysisVO> curOilEfficientPointSta1 = curOilEfficientPointSta1Future.get();
            // 合并主副油箱的结果
            List<OilVolumeAnalysis> curCollect = mainAndAuxiliaryTanksAreCombined(curOilEfficientPointSta, curOilEfficientPointSta1);

            // 构建并返回最终结果
            return OilVolumeAnalysisRes.builder()
                    .oil(curOilEfficientPointSta)
                    .oil1(curOilEfficientPointSta1)
                    .curCollect(curCollect)
                    .build();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Error while processing oil volume analysis", e);
            // 统一异常处理
            throw new RuntimeException("Error while processing oil volume analysis", e);
        }
    }

    /**
     * 解析加油，减油区间，统计数据
     *
     * @param oilVolumeAnalysis
     * @return
     */
    public OilVolumeRes getRefuelingIntervalRes(List<OilVolumeAnalysis> oilVolumeAnalysis) {
        // 加油区间
        List<List<OilVolumeAnalysis>> refuelSection = new ArrayList<>();
        // 减油区间
        List<List<OilVolumeAnalysis>> stealOilList = new ArrayList<>();

        // 排序：先按 pointDt 升序，如果相同且存在id字段时才按 id 升序
        oilVolumeAnalysis.sort(Comparator.comparing(OilVolumeAnalysis::getPointDt) // 按 pointDt 排序
                .thenComparing(
                        OilVolumeAnalysis::getId,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ));

        Integer curType = null;
        List<OilVolumeAnalysis> oilVolumeAnalyses = new ArrayList<>();
        for (int i = 0; i < oilVolumeAnalysis.size(); i++) {
            OilVolumeAnalysis item = oilVolumeAnalysis.get(i);
            if (Objects.isNull(item.getType())) {
                if (!CollectionUtils.isEmpty(oilVolumeAnalysis) && !Objects.isNull(curType)) {
                    if (curType == 1) {
                        stealOilList.add(oilVolumeAnalyses);
                    } else {
                        refuelSection.add(oilVolumeAnalyses);
                    }
                    oilVolumeAnalyses = new ArrayList<>();
                }
                curType = null;
                continue;
            }
            if (item.getType() == 0) {
                if (Objects.nonNull(curType) && curType.compareTo(item.getType()) != 0) {
                    stealOilList.add(oilVolumeAnalyses);
                    oilVolumeAnalyses = new ArrayList<>();
                }
                curType = 0;
                oilVolumeAnalyses.add(item);
            }
            if (item.getType() == 1) {
                if (Objects.nonNull(curType) && curType.compareTo(item.getType()) != 0) {
                    refuelSection.add(oilVolumeAnalyses);
                    oilVolumeAnalyses = new ArrayList<>();
                }
                curType = 1;
                oilVolumeAnalyses.add(item);
            }
            if (i == oilVolumeAnalysis.size() - 1) {
                if (curType == 1) {
                    stealOilList.add(oilVolumeAnalyses);
                } else {
                    refuelSection.add(oilVolumeAnalyses);
                }
            }
        }

        OilVolumeRes oilVolumeRes = new OilVolumeRes();
        oilVolumeRes.setOilEfficientPointSta(oilVolumeAnalysis);
        oilVolumeRes.setRefuelSection(refuelSection);
        oilVolumeRes.setStealOilSection(stealOilList);
        return oilVolumeRes;
    }


    // 计算每分钟加油的速率
    public BigDecimal calculateAverageOil(BigDecimal totalOil, long seconds) {
        // 计算平均每秒的加油量
        BigDecimal avgPerSecond = totalOil.divide(BigDecimal.valueOf(seconds), 2, BigDecimal.ROUND_HALF_UP);
        // 计算1分钟的秒数
        long oneMinuteSeconds = 60;
        // 计算平均每分钟的加油量
        BigDecimal avgPerMinute = avgPerSecond.multiply(BigDecimal.valueOf(oneMinuteSeconds));
        return avgPerMinute;
    }


    public List<BluetoothPosition> bluetoothMainAndAuxiliaryTanksAreCombined(List<BluetoothPosition> mainPositions, List<BluetoothPosition> auxPositions) {
        if (CollectionUtils.isEmpty(mainPositions) && CollectionUtils.isEmpty(auxPositions)){
            return Collections.emptyList();
        }
        if (!CollectionUtils.isEmpty(mainPositions) && CollectionUtils.isEmpty(auxPositions)){
            return mainPositions;
        }
        if (CollectionUtils.isEmpty(mainPositions)){
            return auxPositions;
        }
        List<BluetoothPosition> all = new ArrayList<>();
        all.addAll(mainPositions);
        all.addAll(auxPositions);
        all.sort(Comparator.comparing(BluetoothPosition::getPointDt));
        Integer fuelTankType = null;

        List<BluetoothPosition> res = new ArrayList<>();
        BluetoothPosition lastOil = null;
        BluetoothPosition lastOil1 = null;
        for (int i = 0; i < all.size(); i++) {
            BluetoothPosition curOil = all.get(i);
            if (i == 0) {
                // 主油箱
                if (curOil.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                    lastOil = all.get(i);
                    fuelTankType = FuelTankTypeEnum.MAIN_FUEL_TANK.getType();
                }
                // 副油箱
                if (curOil.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())) {
                    lastOil1 = all.get(i);
                    fuelTankType = FuelTankTypeEnum.DROP_TANKS.getType();
                }
            }
            // 当前点是主油箱点，补副油箱值
            if (curOil.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                BluetoothPosition oilVolumeAnalysis = new BluetoothPosition();
                BeanUtils.copyProperties(curOil, oilVolumeAnalysis);
                Map<String, String> exDataMap = ExDataUtil.getDataMap(oilVolumeAnalysis.getExData());
                // 判断是否切换油箱
                if (!fuelTankType.equals(curOil.getFuelTankType())) {
                    lastOil1 = null;
                    fuelTankType = curOil.getFuelTankType();
                }
                if (Objects.isNull(lastOil1)) {
                    lastOil1 = getBluetoothLatestOilVolume(all, i, FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
                }
                // 如果上一个点没有副油箱，或者当前点的副油箱开关是关闭状态，则不给该点补副油箱的值
                if (Objects.nonNull(lastOil1)) {
                    Map<String, String> lastOil1ExDataMap = ExDataUtil.getDataMap(lastOil1.getExData());
                    String ov1 = lastOil1ExDataMap.get("ov1");
                    String ob1 = lastOil1ExDataMap.get("ob1");
                    String resex = lastOil1ExDataMap.get("resex");
                    if (StringUtil.isNotBlank(ov1)){
                        exDataMap.put("ov1", ov1);
                    }
                    if (StringUtil.isNotBlank(ob1)){
                        exDataMap.put("ob1", ob1);
                    }
                    if (StringUtil.isNotBlank(resex)){
                        exDataMap.put("resex", resex);
                    }
                    oilVolumeAnalysis.setExData(PositionUtil.exDataMap2String(exDataMap));
                }
                res.add(oilVolumeAnalysis);
            }

            // 当前点是副油箱点，补主油箱值
            if (curOil.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())) {
                BluetoothPosition oilVolumeAnalysis = new BluetoothPosition();
                BeanUtils.copyProperties(curOil, oilVolumeAnalysis);
                Map<String, String> exDataMap = ExDataUtil.getDataMap(oilVolumeAnalysis.getExData());
                // 判断是否切换油箱
                if (!fuelTankType.equals(curOil.getFuelTankType())) {
                    lastOil = null;
                    fuelTankType = curOil.getFuelTankType();
                }
                if (Objects.isNull(lastOil)) {
                    lastOil = getBluetoothLatestOilVolume(all, i, FuelTankTypeEnum.DROP_TANKS.getType());
                }
                if (Objects.nonNull(lastOil)) {
                    Map<String, String> lastOilExDataMap = ExDataUtil.getDataMap(lastOil.getExData());
                    String ov = lastOilExDataMap.get("ov");
                    String ob = lastOilExDataMap.get("ob");
                    String resStr = lastOilExDataMap.get("res");
                    if (StringUtil.isNotBlank(ov)){
                        exDataMap.put("ov", ov);
                    }
                    if (StringUtil.isNotBlank(ob)){
                        exDataMap.put("ob", ob);
                    }
                    if (StringUtil.isNotBlank(resStr)){
                        exDataMap.put("res", resStr);
                    }
                    oilVolumeAnalysis.setExData(PositionUtil.exDataMap2String(exDataMap));
                }
                res.add(oilVolumeAnalysis);
            }
        }
        // 数据互补后会出现同一时间多个点的数据,这里需要进行去重,仅保留后一个
        Map<String, BluetoothPosition> uniqueMap = res.stream()
                .collect(Collectors.toMap(
                        BluetoothPosition::getPointDt, // 以pointDt作为键
                        oilSta -> oilSta,    // 值对象本身
                        (existingValue, newValue) -> newValue // 键重复时，保留新值（即后面出现的）
                ));
        List<BluetoothPosition> result = uniqueMap.values().stream().collect(Collectors.toList());
        result.sort(Comparator.comparing(BluetoothPosition::getPointDt));
        return result;
    }

    /**
     * 从减油区间中获取总油耗
     *
     * @param stealOilSection
     * @return
     */
    public  double getOilConsumption(List<List<OilVolumeAnalysis>> stealOilSection) {
        double oilConsumption = 0L;
        for (List<OilVolumeAnalysis> subSteal : stealOilSection) {
            OilVolumeAnalysis firstSteal = subSteal.get(0);
            OilVolumeAnalysis lastSteal = subSteal.get(subSteal.size() - 1);

            // 是否是关闭副油箱后，导致油量骤减，如果是则过滤关闭副油箱的骤减数据
            if (lastSteal.getFuelTankType().equals(FuelTankTypeEnum.DROP_TANKS.getType())
                    && PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(lastSteal.getAuxSwitch())) {
                List<OilVolumeAnalysis> collect = subSteal.stream()
                        .filter(item -> !PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(item.getAuxSwitch()))
                        .collect(Collectors.toList());
                if (collect.size() > 2) {
                    firstSteal = collect.get(0);
                    lastSteal = collect.get(collect.size() - 1);
                } else {
                    continue;
                }
            }

            Integer oilNum = firstSteal.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
            Double tempStealCount = 0.0;
            if (oilNum == 1) {
                tempStealCount = firstSteal.getOil() - lastSteal.getOil();
            } else {
                tempStealCount = firstSteal.getOil1() - lastSteal.getOil1();
            }
            oilConsumption += tempStealCount;
        }
        if (oilConsumption < 0) {
            oilConsumption = 0;
        }
        return oilConsumption;
    }
}