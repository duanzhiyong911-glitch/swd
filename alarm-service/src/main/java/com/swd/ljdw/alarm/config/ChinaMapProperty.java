package com.swd.ljdw.alarm.config;

import com.swd.ljdw.alarm.entity.dto.mid.Point;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * 中国区域判断
 * @author zzc
 * 2021年9月18日
 */
@Data
@Slf4j
@Component
public class ChinaMapProperty {
    private List<Point> ptsGuge= new ArrayList<>(150);
    private List<Point> ptsBaidu= new ArrayList<>(150);
    private List<Point> ptsGaode= new ArrayList<>(150);

    @Value("${alarm.china.gugei.area}")
    private String gugeArea;
    @Value("${alarm.china.gaode.area}")
    private String gaodeArea;
    @Value("${alarm.china.baidu.area}")
    private String baiduArea;

    @PostConstruct
    public void init(){
        this.ptsGuge = getMapPoint(this.gugeArea);
        this.ptsBaidu = getMapPoint(this.baiduArea);
        this.ptsGaode = getMapPoint(this.gaodeArea);
    }

    /**解析点位信息*/
    private List<Point> getMapPoint(String pointsString){
        List<Point> points = new ArrayList<>();
        try {
            String[] pointArray=pointsString.split(";");
            for(String point:pointArray){
                String[] pointxy=point.split(",");
                if(pointxy.length==2){
                    Point pointC=new Point(Double.parseDouble(pointxy[0]),Double.parseDouble(pointxy[1]));
                    points.add(pointC);
                }
            }
        } catch (Exception e) {
            log.error("加载演示中国区域_版本配置文件失败",e);
        }
        return points;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("ChinaMapProperty{");
        sb.append("gugeArea='").append(gugeArea).append('\'');
        sb.append(", gaodeArea='").append(gaodeArea).append('\'');
        sb.append(", baiduArea='").append(baiduArea).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
