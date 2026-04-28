package com.swd.ljdw.location.util;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.location.entity.dto.business.OilVolumeRes;
import com.swd.ljdw.location.entity.dto.third.OilDTO;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description OilStatisticsUtils
 * @Author wangyi
 * @Date 2024-11-02
 */
@Slf4j
@Component
public class OilStatisticsUtils {
    
    /**
     * 加油区间
     * 1,获取第一个点的油量值为当前油量值
     * 2,遍历所有点，判断遍历点A与当前油量值的大小，遍历点与当前油量值一样则遍历点A为过滤点
     * 2.1：遍历点油量A > 当前油量值
     * 2.1.1：遍历点A后面两个点油量都是递增 且 这两个递增点的速度都 < 5   ？？？？？？如果速度大于5且递增呢？异常点
     * 则 将A点的前一个点A1作为加油开始点，从A1点开始取25分钟内的所有点。且选出这些点中的油量最大值的第一个点为B点,A1与B之间的所有点都需要归档
     * *   2.1.2：后续遍历，当前油量更新为B点油量值
     * 2.2：遍历点油量A > 当前油量值
     * 2.2.1：遍历点油量A后面2个点的油量不是递增 且 后续某点C点油量值等于当前点油量值 则 A点到C点都为抖动点，过滤【向上抖动】
     * <p>
     * 2.3：遍历点油量A < 当前油量值
     * 2.3.1：后续又出现比遍历点A油量小的点C点，则A点为油量下降点需归档
     * *   2.3.2：后续遍历，当前油量更新为A点油量值    ？？？？？为什么是A点油量值？不应该是C点油量值吗？
     * 2.4：遍历点油量A < 当前油量值
     * 2.4.4：后续出现比A点油量一样的点C点，则从A点到C点都为过滤点【向下抖动】
     *
     * @param trackPositions
     */
    public OilVolumeRes getRefuelingIntervalV2(List<Position> trackPositions, CarDto car) {
        if (CollectionUtils.isEmpty(trackPositions) || trackPositions.size() < 3) {
            return new OilVolumeRes();
        }
        // 加油区间
        //        List<List<OilVolumeAnalysis>> refuelSection = new ArrayList<>();
        // 减油区间
        //        List<List<OilVolumeAnalysis>> stealOilList = new ArrayList<>();
        // 油量统计数据
        List<OilVolumeAnalysis> oilEfficientPointSta = new ArrayList<>();
        
        List<OilVolumeAnalysis> trackPositionsOilList = trackPositions.stream().map(pos -> posToOilVolume(pos, null, car))
                .filter(item->item.getOil() > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(trackPositionsOilList)) {
            return new OilVolumeRes();
        }
        OilVolumeAnalysis curOilVolume = trackPositionsOilList.get(0);
        oilEfficientPointSta.add(curOilVolume);
        
        OilVolumeAnalysis ergodicCurOilDto = null;
        
        int skipIndex = 0;
        for (int i = 1; i < trackPositionsOilList.size(); i++) {
            // 判断是否需要
            if (skipIndex > 0){
                --skipIndex;
                continue;
            }
            
            ergodicCurOilDto = trackPositionsOilList.get(i);
            // 遍历点与当前油量值一样则遍历点A为过滤点,更新当前油量对象
            if (ergodicCurOilDto.getOil().compareTo(curOilVolume.getOil()) == 0) {
                log.debug("【相等过滤】遍历点油量：{}，当前油量值：{}", ergodicCurOilDto.getOil(), curOilVolume.getOil());
                curOilVolume = trackPositionsOilList.get(i);
                continue;
            }
            
            // 遍历点油量 > 当前油量值
            if (ergodicCurOilDto.getOil() > curOilVolume.getOil()) {
                // 检查油量是否递增
                boolean increaseFlag = checkOilIncrement(trackPositionsOilList, i);
                // 递增
                if (increaseFlag) {
                    ArrayList<OilVolumeAnalysis> refuelRes = new ArrayList<>();
                    OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis();
                    BeanUtils.copyProperties(curOilVolume,oilVolumeAnalysis);
                    oilVolumeAnalysis.setType(0);
                    refuelRes.add(oilVolumeAnalysis);
                    
                    // 开始加油点
                    OilVolumeAnalysis startOilDTO = curOilVolume;
                    // 获取当前点前一个点A1
                    if (i - 1 >= 1) {
                        OilVolumeAnalysis oilVolume = trackPositionsOilList.get(i - 1);
                        startOilDTO = oilVolume;
                    }
                    // 取遍历点前一个点A1点开始取25分钟内的所有点
                    List<OilVolumeAnalysis> conformToPoints = getOilVolumesByTime(trackPositionsOilList, startOilDTO.getPointDt());
                    if (CollectionUtils.isEmpty(conformToPoints)){
                        continue;
                    }
                    // 获取选中点最大油量点
                    OilVolumeAnalysis maxOilDTO = conformToPoints.stream().max(Comparator.comparingDouble(OilVolumeAnalysis::getOil)).orElseGet(null);
                    
                    // A1与B之间的所有点都需要归档
                    if (Objects.nonNull(maxOilDTO)) {
                        // 获取开始加油点索引
                        int startRefuelIndex = trackPositionsOilList.indexOf(startOilDTO);
                        int maxOilIndex = trackPositionsOilList.indexOf(maxOilDTO);
                        
                        // 跳过所有加油点，获取最后加油点索引
                        skipIndex = maxOilIndex - i;
                        
                        // 截取所有加油点
                        List<OilVolumeAnalysis> archiveCollection = trackPositionsOilList.subList(startRefuelIndex, maxOilIndex + 1);
                        // 把所有截取出的有量统计点设置为加油点
                        List<OilVolumeAnalysis> collect = archiveCollection.stream().map(item -> item.setType(0)).collect(Collectors.toList());
                        refuelRes.addAll(collect);
                        // 将加油点放入加油区间
                        //                        refuelSection.add(refuelRes);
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
                OilVolumeAnalysis beginToDrop = new OilVolumeAnalysis();
                BeanUtils.copyProperties(trackPositionsOilList.get(i - 1), beginToDrop);
                
                // 下降点
                OilVolumeAnalysis toDrop = new OilVolumeAnalysis();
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
                OilVolumeAnalysis endtoDrop = new OilVolumeAnalysis();
                BeanUtils.copyProperties(trackPositionsOilList.get(j), endtoDrop);
                
                // 判断变化点是否大于下降点，如果大于则需要将 开始下降点和下降点设置为下降类型，并放入油量统计集合中，最后需要更新当前油量值
                if (trackPositionsOilList.get(j).getOil().compareTo(toDrop.getOil()) > 0) {
                    //  下降开始点
                    beginToDrop.setType(1);
                    // 下降点
                    toDrop.setType(1);
                    List<OilVolumeAnalysis> stealOil = new ArrayList<>();
                    stealOil.add(beginToDrop);
                    stealOil.add(toDrop);
                    //                    stealOilList.add(stealOil);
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
                    
                    List<OilVolumeAnalysis> stealOil = new ArrayList<>();
                    stealOil.add(beginToDrop);
                    stealOil.add(toDrop);
                    stealOil.add(endtoDrop);
                    //                    stealOilList.add(stealOil);
                    
                    oilEfficientPointSta.addAll(stealOil);
                    curOilVolume = endtoDrop;
                    skipIndex = j - i;
                }
            }
        }
        // 处理第一个点位的type
        if (!CollectionUtils.isEmpty(oilEfficientPointSta) && oilEfficientPointSta.size() > 1 && oilEfficientPointSta.get(0).getPointDt().equals(oilEfficientPointSta.get(1).getPointDt())) {
            oilEfficientPointSta.get(0).setType(oilEfficientPointSta.get(1).getType());
        }
        
        OilVolumeRes oilVolumeRes = new OilVolumeRes();
        oilVolumeRes.setOilEfficientPointSta(oilEfficientPointSta.stream().distinct().collect(Collectors.toList()));
        //        oilVolumeRes.setRefuelSection(refuelSection);
        //        oilVolumeRes.setStealOilSection(stealOilList);
        return oilVolumeRes;
    }
    
    
    private static int checkAfterFilter(List<OilVolumeAnalysis> trackPositionsOilList, OilVolumeAnalysis ergodicCurOilDto, int i) {
        if (i == trackPositionsOilList.size() - 1) {
            return i;
        }
        int j = i + 1;
        // 过滤后面一样的点
        boolean getAfter = true;
        while (getAfter) {
            if (j < trackPositionsOilList.size() - 2) {
                if (trackPositionsOilList.get(j).getOil().compareTo(ergodicCurOilDto.getOil()) == 0) {
                    j++;
                } else {
                    getAfter = false;
                }
            } else {
                getAfter = false;
            }
        }
        return j;
    }
    
    private List<OilVolumeAnalysis> getOilVolumesByTime(List<OilVolumeAnalysis> trackPositions, String pointDt) {
        if (CollectionUtils.isEmpty(trackPositions)) {
            return Collections.emptyList();
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
            Date startTime = sdf.parse(pointDt);
            
            // 将时间往后延迟 25 分钟
            Date endTime = DateUtil.offset(startTime, DateField.MINUTE, 25);
            
            // 从列表中筛选出时间在指定范围内的数据
            List<OilVolumeAnalysis> filteredList = trackPositions.stream()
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
    
    
    private OilVolumeAnalysis posToOilVolume(Position pos, Integer type, CarDto car) {
        OilDTO curOilDto = ExDataUtil.autoParseToBean(pos, OilDTO.class, false);
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        try {
            long time = sdf.parse(pos.getPointDt()).getTime();
            OilVolumeAnalysis oilVolumeAnalysis = new OilVolumeAnalysis(car.getCarId(), pos.getImei(),
                    ACCUtil.getSimpleAcc(pos.getExData()) ? 1 : 0, curOilDto.getOil(),
                    curOilDto.getOil1(), pos.getPointDt(),
                    pos.getSpeed(), type, pos.getLon(),
                    pos.getLat(), pos.getLonc(), pos.getLatc(), time);
            return oilVolumeAnalysis;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        
    }
    
    /**
     * 判断油量是否递增
     * 遍历点A后面两个点油量都是递增
     *
     * @param trackPositions
     * @param i
     */
    private boolean checkOilIncrement(List<OilVolumeAnalysis> trackPositions, int i) {
        if (i + 2 > trackPositions.size() - 1) {
            return false;
        }
        // 当前遍历点
        OilVolumeAnalysis ergodicCurOilDto = trackPositions.get(i);
        OilVolumeAnalysis oilDTO1 = trackPositions.get(i + 1);
        OilVolumeAnalysis oilDTO2 = trackPositions.get(i + 2);
        // 判断油量是否是递增
        if (ergodicCurOilDto.getOil() < oilDTO1.getOil() && ergodicCurOilDto.getOil() < oilDTO2.getOil()) {
            // 这两个递增点的速度都 < 5
            if (oilDTO1.getSpeed() < 5 && oilDTO2.getSpeed() < 5) {
                return true;
            }
            log.warn("递增点的速度大于5！！！");
        }
        return false;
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
        
        Integer curType = null;
        List<OilVolumeAnalysis> oilVolumeAnalyses = new ArrayList<>();
        for (int i = 0; i < oilVolumeAnalysis.size(); i++) {
            OilVolumeAnalysis item = oilVolumeAnalysis.get(i);
            if (Objects.isNull(item.getType())) {
                if (!CollectionUtils.isEmpty(oilVolumeAnalysis) && !Objects.isNull(curType)){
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
    public BigDecimal calculateAverageOil(BigDecimal totalOil, long seconds){
        // 计算平均每秒的加油量
        BigDecimal avgPerSecond = totalOil.divide(BigDecimal.valueOf(seconds), 2, BigDecimal.ROUND_HALF_UP);
        // 计算1分钟的秒数
        long oneMinuteSeconds = 60;
        // 计算平均每分钟的加油量
        BigDecimal avgPerMinute = avgPerSecond.multiply(BigDecimal.valueOf(oneMinuteSeconds));
        return avgPerMinute;
    }
}
