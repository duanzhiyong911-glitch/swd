package com.swd.ljdw.device.config.properties;

import com.swd.ljdw.device.entity.pojo.Point;
import com.swd.ljdw.device.util.LogUtil;
import lombok.Data;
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
@Component
public class ChinaMapProperty {
    private List<Point> ptsGuge= new ArrayList<>(150);
    private List<Point> ptsBaidu= new ArrayList<>(150);
    private List<Point> ptsGaode= new ArrayList<>(150);

    @Value("${china.gugei.area}")
    private String gugeArea;
    @Value("${china.gaode.area}")
    private String gaodeArea;
    @Value("${china.baidu.area}")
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
            LogUtil.error("加载演示中国区域_版本配置文件失败",e);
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
