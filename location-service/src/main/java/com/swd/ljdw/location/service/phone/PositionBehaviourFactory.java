package com.swd.ljdw.location.service.phone;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.util.DistanceUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yanzu
 * @description 定位行为工厂
 * @create 2023-06-20 10:18
 **/
@Component
public class PositionBehaviourFactory {

    @Autowired
    private KeepMotionless keepMotionless;

    @Autowired
    private KeepSports keepSports;

    @Autowired
    private MotionlessToSports motionlessToSports;

    @Autowired
    private SportsToMotionless sportsToMotionless;

    @Autowired
    private InitStatus initStatus;

    /**
     * 判定位移的最小距离为50
     */
    public final static Double MIN_DISTANCE = 50D;

    private static HashMap<String,PositionBehaviour> behaviours = new HashMap<>();

    @PostConstruct
    private void buildMap(){
        behaviours.put(PhonePositionStatus.MOTIONLESS,keepMotionless);
        behaviours.put(PhonePositionStatus.SPORTS,keepSports);
        behaviours.put(PhonePositionStatus.MOTIONLESS_TO_SPORTS,motionlessToSports);
        behaviours.put(PhonePositionStatus.SPORTS_TO_MOTIONLESS,sportsToMotionless);
        behaviours.put(PhonePositionStatus.INIT,initStatus);
    }

    public static PositionBehaviour getBehaviour(PhonePosition currentPosition, List<PhonePosition> hisPosition){
        PhonePosition lastPosition = hisPosition.get(hisPosition.size() - 1);
        List<Double> distanceList = getDistanceList(currentPosition,hisPosition);
        if (! lastPosition.getToken().equals(currentPosition.getToken())){
            behaviours.get(PhonePositionStatus.INIT);
        }
        if (PhonePositionStatus.MOTIONLESS.equals(lastPosition.getStatus())){
            List<Double> list = distanceList.stream().filter(d -> d.compareTo(MIN_DISTANCE) > 0).collect(Collectors.toList());
            if (CollUtil.isEmpty(list)){
                return behaviours.get(PhonePositionStatus.MOTIONLESS);
            }else {
                return behaviours.get(PhonePositionStatus.MOTIONLESS_TO_SPORTS);
            }
        }else if (PhonePositionStatus.SPORTS.equals(lastPosition.getStatus())){
            List<Double> list = distanceList.stream().filter(d -> d.compareTo(MIN_DISTANCE) < 0).collect(Collectors.toList());
            if (CollUtil.isEmpty(list)){
                return behaviours.get(PhonePositionStatus.SPORTS);
            }else {
                return behaviours.get(PhonePositionStatus.SPORTS_TO_MOTIONLESS);
            }
        }else if (PhonePositionStatus.MOTIONLESS_TO_SPORTS.equals(lastPosition.getStatus())){
            return behaviours.get(PhonePositionStatus.MOTIONLESS_TO_SPORTS);
        }else if (PhonePositionStatus.SPORTS_TO_MOTIONLESS.equals(lastPosition.getStatus())){
            return behaviours.get(PhonePositionStatus.SPORTS_TO_MOTIONLESS);
        }
        return behaviours.get(PhonePositionStatus.MOTIONLESS);
    }

    public static List<Double> getDistanceList(PhonePosition phonePosition, List<PhonePosition> hisPosition){
        List<Double> distanceList = new ArrayList<>(hisPosition.size());
        for (PhonePosition position : hisPosition) {
            Double distance = DistanceUtils.calculateDistance(phonePosition, position);
            distanceList.add(distance);
        }
        return distanceList;
    }
}
