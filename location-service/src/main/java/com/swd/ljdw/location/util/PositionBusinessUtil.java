package com.swd.ljdw.location.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.location.entity.dto.business.AuxiliaryTank;
import com.swd.ljdw.location.entity.dto.business.RefuelSta;
import com.swd.ljdw.location.entity.dto.third.OilDTO;
import com.swd.ljdw.location.entity.po.Position;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PositionBusinessUtil {

    /**最大速率 60L/分  60L/60S = 1*/
    private static final float MAX_RATE = 5F;
    /**最小速率 18L/分  == 30L/60*/
    private static final float MIN_RATE = 0.30F;
    /**加油时-行使速度默认 20km/h 以下*/
    private static final int RERULE_MIN_SPEED = 20;

    /** (普通的)抽油速率（被偷油....）40L/SECOND */
    private static final float MIN_PUMPING_RATE = 0.67F;
    /** (超强)抽油速率（被偷油....）700L/SECOND _取500L/Mintue*/
    private static final float MAX_PUMPING_RATE = 8F;
    private static float SECOND = 1000F;

    public static void pointTypeCustom(List<Position> positionList, Integer machineType) {
        if (!machineType.equals(MachineTypeID.S13B) || CollUtil.isEmpty(positionList)) {
            return;
        }
        for (Position position : positionList) {
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(machineType, position.getPointType());
            if (CharSequenceUtil.isNotBlank(pointTypeDes)) {
                position.setPointTypeDes(pointTypeDes);
            }
        }
    }

    public static String pointTypeDesCustom(Integer machineType, Integer pointType) {
        if (!machineType.equals(MachineTypeID.S13B) && !machineType.equals(MachineTypeID.S05)) {
            return "";
        }
        if (PointTypeConstant.POINT_TYPE_GPS.equals(pointType) && machineType.equals(MachineTypeID.S13B)) {
            return "北斗定位";
        } else if (PointTypeConstant.POINT_TYPE_UNKOWN.equals(pointType)) {
            return "基站定位";
        }

        return "";
    }

    public static void filterStillPosition(List<Position> positionList, Integer machineType) {
        if (!machineType.equals(MachineTypeID.S116B)) {
            return;
        }
        double[] lastPos = new double[2];
        boolean firstStillPos = false;

        Iterator<Position> iterator = positionList.iterator();
        while (iterator.hasNext()) {
            Position pos = iterator.next();
            if (pos.getSpeed() > 10 || PointTypeConstant.POINT_TYPE_CELL.equals(pos.getPointType())
                    || PointTypeConstant.POINT_TYPE_WIFI.equals(pos.getPointType()) || PointTypeConstant.POINT_TYPE_UNKOWN.equals(pos.getPointType())) {
                firstStillPos = false;
                lastPos = new double[2];
                continue;
            }

            //若定位点速度为0
            //如果是第一个速度为零的GPS定位点，记录下经纬度
            if (!firstStillPos && PointTypeConstant.POINT_TYPE_GPS.equals(pos.getPointType()) && pos.getSpeed() <= 10) {
                lastPos[0] = pos.getLon();
                lastPos[1] = pos.getLat();
                firstStillPos = true;

            } else if (firstStillPos && PointTypeConstant.POINT_TYPE_GPS.equals(pos.getPointType()) && pos.getSpeed() <= 10) {
                double distance = MapUtils.GetDistance(lastPos[0], lastPos[1], pos.getLon(), pos.getLat());//单位：米
                //当前定位点与第一个速度为零的定位点，计算距离，如果距离小于100米，丢弃该定位点
                if (new BigDecimal(distance).compareTo(new BigDecimal(200)) < 0) {
                    iterator.remove();
                } else {
                    firstStillPos = false;
                    lastPos = new double[2];
                }
            }
        }
    }

    /**通用副油箱计算-与主邮箱运算一致*/
    public static AuxiliaryTank hanldeAuxiliaryTank(List<Position> trackPositions, float minRate, float maxRate, Long changeSecondTime, int oilNum) {
        AuxiliaryTank tank = new AuxiliaryTank();

        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        JSONObject jsonObject = new JSONObject();

        //下标 n-1
        Position prePos = trackPositions.get(0);
        Position curPos = new Position();

        //第一个点的油量
        OilDTO preOilDto = ExDataUtil.autoParseToBean(jsonObject, prePos, OilDTO.class, false);
        OilDTO curOilDto = new OilDTO();

        /**加油区间 两两一组*/
        List<List<RefuelSta>> refuelIntervals = new ArrayList<>();
        //加油区间
        List<RefuelSta> sectionReful = new ArrayList<>();
        double firstOilValue = preOilDto.getOil1();

        long preTimes;
        long curTimes;
        boolean isRefule = false;

        /**是否偷油点*/
        boolean isSteal = false;
        int unchangeCount = 0;

        //偷油区间-- Buddha bless  modified by saiuna 2021-08-06 区分主副邮箱加油
        List<List<RefuelSta> > stealIntervals = new ArrayList<>();
        List<RefuelSta> sectionSteal = new ArrayList<>();
        try {
            preTimes = sdf.parse(prePos.getPointDt()).getTime();
            //目前仅考虑 主油箱 ，尚未有副油箱
            for (int i = 1; i < trackPositions.size(); i++) {
                curPos = trackPositions.get(i);
                curOilDto = ExDataUtil.autoParseToBean(jsonObject, curPos, OilDTO.class, false);
                curTimes = sdf.parse(curPos.getPointDt()).getTime();


                //考虑波动值, 加油时 是否会出现波动值，尽量减少波动区间
                double diffOil = curOilDto.getOil1() - preOilDto.getOil1();
//				long diffTimes = curTimes - preTimes;  //是否会出现两者时间一致~ 而导致 ArithmeticException: / by zero
                //加油速率默认 21 ~ 60 区间 （ 20L/SECOND or 60/SECOND）
                if (diffOil > 0) {
                    float curRate = (float) (diffOil) / ((curTimes - preTimes) / SECOND);
                    //是否在正常速率内 （默认速率 待大量数据做校准，调试））
                    boolean curIsRefule = curRate >= minRate && curRate <= maxRate && curPos.getSpeed() < RERULE_MIN_SPEED;
//					if (isRefule) {
//						//连续加油__加油时期瞬间波动值
//					}
                    if (curIsRefule) {
                        isRefule = true;
                        RefuelSta curRefuelSta = new RefuelSta(curOilDto.getOil1(), curPos.getPointDt(), curTimes,
                                curPos.getLon(), curPos.getLat(), curPos.getLonc(), curPos.getLatc());
                        //前一个点仅在第一次添加
                        if (sectionReful.size() == 0) {
                            RefuelSta preRefuelSta = new RefuelSta(preOilDto.getOil1(), prePos.getPointDt(), preTimes,
                                    prePos.getLon(), prePos.getLat(), prePos.getLonc(), prePos.getLatc());
                            sectionReful.add(preRefuelSta);
                        }
                        sectionReful.add(curRefuelSta);
                    }

                    //上一个点是否 误判为 偷油点
                    if (isSteal) {
                        double diffOilWithSteal = sectionSteal.get(0).getVolume() - curOilDto.getOil1();
                        //暂定 波动值为 6
                        if (Math.abs(diffOilWithSteal) < 6) {
                            isSteal = false;
                            sectionSteal = new ArrayList<>();
                        }
                    }
                    unchangeCount = 0;
                    prePos = curPos;
                    preOilDto = curOilDto;
                    preTimes = curTimes;
                    continue;
                }

                //区间结算
                //上一个点还在加油时， 突然中断为0, 或者波动过大时，
                if (isRefule) {
                    //为0时 ------- 应该可以直接判断为异常~抛弃掉- 待测试及优化
                    if (curOilDto.getOil1() == 0) {
                        unchangeCount = 0;
                        //加油异常点（加油中是否出现波动，油量值为0 或 油量差 <= 0.....）
                        float curRate = (float) (-diffOil) / ((curTimes - preTimes) /  SECOND);
                        //异常速率-继续视为加油, 抛弃该点 油量点
                        if (curRate > maxRate) {
                            //仅更新定位点
                            prePos = curPos;
                            continue;
                        }
                    } else if (diffOil == 0) {
                        //终止或结束
                        unchangeCount++;
                        //连续三次 变化为0 || 存在断续加油情况， 此处微调 但结果变动大, modified by saiuna 2021-08-09，待更多数据完善
                        if (unchangeCount >= 3 || (curTimes - preTimes)  > 60 * SECOND) {
                            refuelIntervals.add(sectionReful);
                            isRefule = false;
                            preTimes = curTimes;
                            sectionReful = new ArrayList<>();
                            unchangeCount = 0;
                        }
                        //跳过该时间
                        prePos = curPos;
                        preOilDto = curOilDto;
//						preTimes = curTimes;
                        continue;
                    }
                    //正常 -- 加油结束点， 油量不在变化（主要） 甚至减少时（次要，驾驶一段时间才会减少） 在正常情况下
                    if (diffOil < 0) {
                        /**若是加油过程中波动造成油量比上一个点少的话，此处逻辑则行不通*/
                        refuelIntervals.add(sectionReful);
                        unchangeCount = 0;
                        isRefule = false;
                        sectionReful = new ArrayList<>();
                    }
                    prePos = curPos;
                    preOilDto = curOilDto;
                    preTimes = curTimes;
                    continue;
                }

                //非加油状态时- 是否为偷油点--待实际数据支持
                if(isSteal || (diffOil < 0 && curPos.getSpeed() == 0 && prePos.getSpeed() == 0)) {
                    float curRate = (float) (-diffOil) / ((curTimes - preTimes) /  SECOND);
                    //偷油时可能存在的油量波动
                    if (curRate > MIN_PUMPING_RATE  && curRate < MAX_PUMPING_RATE) {
                        isSteal = true;
                        RefuelSta curSteal = new RefuelSta(curOilDto.getOil1(), curPos.getPointDt(), curTimes,
                                curPos.getLon(), curPos.getLat(), curPos.getLonc(), curPos.getLatc());
                        curSteal.setStatus(1);
                        //前一个点仅在第一次添加
                        if (sectionSteal.size() == 0) {
                            RefuelSta preSteal = new RefuelSta(preOilDto.getOil1(), prePos.getPointDt(), preTimes,
                                    prePos.getLon(), prePos.getLat(), prePos.getLonc(), prePos.getLatc());
                            preSteal.setStatus(0);
                            sectionSteal.add(preSteal);
                        }
                        sectionSteal.add(curSteal);
                    } else if (Math.abs(diffOil) < 6 && !sectionSteal.isEmpty()) {
                        //Thief are very very happy
                        stealIntervals.add(sectionSteal);
                        isSteal = false;
                        sectionSteal = new ArrayList<>();
                    }

                    prePos = curPos;
                    preOilDto = curOilDto;
                    preTimes = curTimes;
                    continue;
                }

                //last 选手交接
                prePos = curPos;
                preOilDto = curOilDto;
                preTimes = curTimes;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Double totalRefuel = 0D;
        long totalRefuelTimes = 0;
        List<RefuelSta> resultRefule = new ArrayList<>(refuelIntervals.size());
        //默认 60s
        long changeTime = 60 * 1000;
        boolean isCheckChangeTime = false;
        if (changeSecondTime != null && changeSecondTime > 0) {
            isCheckChangeTime = true;
            changeTime = changeSecondTime * 1000;
        }
        // 加油区间
        for (List<RefuelSta> subReful : refuelIntervals) {
            RefuelSta firstRefule = subReful.get(0);
            RefuelSta lastRefule = subReful.get(subReful.size() - 1);
            double tempRefuleCount = lastRefule.getVolume() - firstRefule.getVolume();
            //单次加油太低则去除，暂定 15
            if (tempRefuleCount < 15) {
                continue;
            }
            long tempRefuleTimeStamp = lastRefule.getRefuleTimeStamp() - firstRefule.getRefuleTimeStamp();
            //暂定60s内 不计算在内。
            if (isCheckChangeTime && tempRefuleTimeStamp <= changeTime) {
                continue;
            }
            float curRate = (float) (tempRefuleCount) / (tempRefuleTimeStamp /  SECOND);
            //仪表盘波动太大
            if (curRate < minRate || curRate > maxRate) {
                continue;
            }

            totalRefuel += tempRefuleCount;
            totalRefuelTimes += tempRefuleTimeStamp;

            firstRefule.setStartTime(firstRefule.getRefuleTime());
            firstRefule.setEndTime(lastRefule.getRefuleTime());
            firstRefule.setVolume(tempRefuleCount);
            firstRefule.setOilNum(oilNum);
            resultRefule.add(firstRefule);
        }

        Double totalStealOil = 0D;
        List<RefuelSta> resultSteals = new ArrayList<>(stealIntervals.size() + 1);
        for (List<RefuelSta> subSteal : stealIntervals) {
            RefuelSta firstSteal = subSteal.get(0);
            RefuelSta lastSteal = subSteal.get(subSteal.size() - 1);
            Double tempStealCount = firstSteal.getVolume() - lastSteal.getVolume();
            //单词加油太低则去除，暂定 10
            if (tempStealCount < 10) {
                continue;
            }
            float curRate = tempStealCount.floatValue() / ((firstSteal.getRefuleTimeStamp() - lastSteal.getRefuleTimeStamp()) /  SECOND);
            //偷油时可能存在的油量波动
            if (curRate < MIN_PUMPING_RATE  && curRate > MAX_PUMPING_RATE) {
                continue;
            }
            totalStealOil += tempStealCount;

            firstSteal.setStartTime(firstSteal.getRefuleTime());
            firstSteal.setEndTime(lastSteal.getRefuleTime());
            firstSteal.setVolume(tempStealCount);
            firstSteal.setOilNum(oilNum);
            resultSteals.add(firstSteal);
        }

        //总油耗
        double oilConsumption = firstOilValue - curOilDto.getOil1() + totalRefuel + totalStealOil;
        if (oilConsumption < 0){
            oilConsumption = 0;
        }
        tank.setOilConsumption(oilConsumption);
        tank.setRefuleStas(resultRefule);
        tank.setResultSteals(resultSteals);
        tank.setTotalRefuelTimes(totalRefuelTimes);
        return tank;
    }


    /*public static void filterStillPosition(List<Position> positionList, Integer machineType) {
        if (!MachineTypeConstant.S116B.equals(machineType)) {
            return;
        }
        double[] lastPos = new double[2];
        boolean firstStillPos = false;
        boolean firstGpsPos=false;
        for(Position position:positionList){
            if(firstGpsPos&&PointTypeConstant.POINT_TYPE_CELL.equals(position.getPointType())){

            }
        }
        Iterator<Position> iterator = positionList.iterator();
        while (iterator.hasNext()) {
            Position pos = iterator.next();
            if (pos.getSpeed() > 5 || PointTypeConstant.POINT_TYPE_CELL.equals(pos.getPointType())
                    || PointTypeConstant.POINT_TYPE_WIFI.equals(pos.getPointType()) || PointTypeConstant.POINT_TYPE_UNKOWN.equals(pos.getPointType())) {
                firstStillPos = false;
                lastPos = new double[2];
                continue;
            }

            //若定位点速度为0
            //如果是第一个速度为零的GPS定位点，记录下经纬度
            if (!firstStillPos && PointTypeConstant.POINT_TYPE_GPS.equals(pos.getPointType()) && pos.getSpeed() <= 5) {
                lastPos[0] = pos.getLon();
                lastPos[1] = pos.getLat();
                firstStillPos = true;

            } else if (firstStillPos && PointTypeConstant.POINT_TYPE_GPS.equals(pos.getPointType()) && pos.getSpeed() <= 5) {
                double distance = PositionUtil.getDistance(lastPos[0], lastPos[1], pos.getLon(), pos.getLat());//单位：米
                //当前定位点与第一个速度为零的定位点，计算距离，如果距离大于100米，丢弃该定位点
                if (new BigDecimal(distance).compareTo(new BigDecimal(100)) > 0) {
                    iterator.remove();
                }
            }
        }
    }*/
}
