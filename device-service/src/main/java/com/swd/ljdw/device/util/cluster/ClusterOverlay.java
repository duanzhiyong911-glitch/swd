package com.swd.ljdw.device.util.cluster;

import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.device.entity.pojo.CarCluster;
import com.swd.ljdw.device.entity.pojo.Cluster;
import com.swd.ljdw.device.entity.pojo.LatLng;
import com.swd.ljdw.device.entity.pojo.LatLngBounds;
import com.swd.ljdw.device.util.MapUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

import static java.lang.Math.PI;

/**
 * @author liuhaomin
 * @date 2020/9/14
 */
public class ClusterOverlay {

    /**
     * 自定义多少像素聚合
     */
    private static int mClusterSize = 80;
    /**
     * 表示当前缩放比例下，每像素代表的实际地图距离（单位米）
     */
//    private static double mPXInMeters=58.619102;

    //纬度，经度
    private static final String bounds = "79.533691,24.64918;121.721191,41.756697";
//    private static double mPXInMeters = 2036.7042583905265;

    private static double mClusterDistance = mClusterSize * 2036.7042583905265;
    /**字符串的地图范围*/
    private static LatLngBounds latLngBounds = new LatLngBounds();
//    private static Integer zoom = 6;

    /**
     * 纬度有效范围：-90 到 90
     */
    private static final double MIN_LATITUDE = -90.0;
    private static final double MAX_LATITUDE = 90.0;
    /**
     * 经度有效范围：-180 到 180
     */
    private static final double MIN_LONGITUDE = -180.0;
    private static final double MAX_LONGITUDE = 180.0;

    static {
        //字符串的地图范围变成范围
        LatLng northeast = new LatLng(Double.parseDouble(bounds.split(";")[1].split(",")[1]), Double.parseDouble(bounds.split(";")[1].split(",")[0]));
        LatLng southwest = new LatLng(Double.parseDouble(bounds.split(";")[0].split(",")[1]), Double.parseDouble(bounds.split(";")[0].split(",")[0]));
        latLngBounds.setNortheast(northeast);
        latLngBounds.setSouthwest(southwest);
    }


    /**
     * 前端map.getResolution() * mClusterSize
     */
    public static double getmClusterDistance(double mPXInMeters) {
        return mPXInMeters * mClusterSize;
    }

    /**
     * 获取聚合的数据集合
     */
    public static List<CarCluster> getClusters(List<LatLng> latLngs, Long objectId, Integer objectType) {
        if (CollectionUtils.isEmpty(latLngs)) {
            return Collections.emptyList();
        }
        List<Cluster> mClusters = calculateClusters(latLngs);
        List<CarCluster> carClusters = new ArrayList<>();
        for (Cluster cluster : mClusters) {
            LatLng latLng = cluster.getCenterLatLng();
            if (latLng == null) {
                continue;
            }
            
            double longitude = latLng.longitude;
            double latitude = latLng.latitude;
            
            // 校验经纬度范围，跳过无效数据
            if (latitude < MIN_LATITUDE || latitude > MAX_LATITUDE || longitude < MIN_LONGITUDE || longitude > MAX_LONGITUDE) {
                continue;
            }
            
            //Long userId, Double lon, Double lat, Integer amount, Boolean subFlag, Integer onlineCount, Integer offlineCount
            CarCluster carCluster = new CarCluster(
                    IdUtil.getSnowflakeNextId(),
                    objectId,
                    objectType,
                    longitude,
                    latitude,
                    cluster.getCount(),
                    cluster.getOnlineCount(),
                    cluster.getOfflineCount()
            );
            carClusters.add(carCluster);
        }
        return carClusters;
    }


    /**
     * 方格和距离的算法
     * @param LatLngs       所有的点数据
     * @return 聚合后的数据集合
     */
    private static List<Cluster> calculateClusters(List<LatLng> LatLngs) {
        List<Cluster> mClusters = new ArrayList<>();
        for (LatLng latlng : LatLngs) {
            //0,0 未定位
            if (latlng.longitude == 0 && latlng.latitude == 0) {
                continue;
            }
//            if (latLngBounds.contains(latlng)) {
                Cluster cluster = getClusterFangGe(latlng,mClusters);
                if (cluster != null) {
                    cluster.addCount();
                    if(latlng.getOnline()==0){
                        cluster.addofflineCount();
                    }else{
                        cluster.addonlineCount();
                    }
                } else {
                    cluster = new Cluster(latlng);
                    cluster.addCount();
                    if(latlng.getOnline()==0){
                        cluster.addofflineCount();
                    }else{
                        cluster.addonlineCount();
                    }
                    // 设置中心点的范围
                    LatLngBounds latLngBounds = getAround(latlng, mClusterDistance);
                    cluster.setLatLngBounds(latLngBounds);
                    mClusters.add(cluster);
                }
//            }
        }
        return mClusters;
    }
    
    /**
     * 方格和距离的算法
     *
     * @param objectId
     * @param objectType
     * @param carClusters 所有的点聚合数据
     * @return 聚合后的数据集合
     */
    public static List<CarCluster> calculateClustersSearch(Long objectId, Integer objectType, List<CarCluster> carClusters) {
        List<Cluster> mClusters = new ArrayList<>();
        Map<Cluster, CarCluster> map = new HashMap<>();
        for (CarCluster carCluster : carClusters) {
            LatLng latlng = new LatLng(carCluster.getLat(),carCluster.getLon());
            //0,0 未定位
            if (latlng.longitude == 0 && latlng.latitude == 0) {
                continue;
            }
            Cluster cluster = getClusterFangGe(latlng,mClusters);
            if (cluster != null) {
                CarCluster car = map.get(cluster);
                car.setAmount(car.getAmount() + carCluster.getAmount());
                car.setOfflineCount(car.getOfflineCount() + carCluster.getOfflineCount());
                car.setOnlineCount(car.getOnlineCount() + carCluster.getOnlineCount());
            } else {
                cluster = new Cluster(latlng);
                // 设置中心点的范围
                LatLngBounds latLngBounds = getAround(latlng, mClusterDistance);
                cluster.setLatLngBounds(latLngBounds);
                map.put(cluster, new CarCluster(
                        carCluster.getId(),
                        objectId,
                        objectType,
                        cluster.getCenterLatLng().longitude,
                        cluster.getCenterLatLng().latitude,
                        carCluster.getAmount(),
                        carCluster.getOnlineCount(),
                        carCluster.getOfflineCount()
                ));
                mClusters.add(cluster);
            }
        }
        return new ArrayList<>(map.values());
    }

    /**
     * 方格和距离算法
     * 根据一个点获取是否可以依附的聚合点，没有则返回null
     * @param latLng   判断该点是不是属于聚合中的一个点
     * @param clusters 所有的聚合点
     * @return
     */
    private static Cluster getClusterFangGe(LatLng latLng, List<Cluster> clusters) {
        for (Cluster cluster : clusters) {
            if (cluster.getLatLngBounds().contains(latLng)) {
                return cluster;
            }
        }
        return null;
    }

    /**
     * 根据中心点 和 距离算出方格  东北和西南的经纬度
     * @param source
     * @param raidus 单位米
     * @return
     */
    public static LatLngBounds getAround(LatLng source, Double raidus) {
        Double latitude = source.latitude;
        Double longitude = source.longitude;

        Double degree = (24901 * 1609) / 360.0;
        double raidusMile = raidus;

        Double dpmLat = 1 / degree;
        Double radiusLat = dpmLat * raidusMile;
        Double minLat = latitude - radiusLat;
        Double maxLat = latitude + radiusLat;

        Double mpdLng = degree * Math.cos(latitude * (PI / 180));
        Double dpmLng = 1 / mpdLng;
        Double radiusLng = dpmLng * raidusMile;
        Double minLng = longitude - radiusLng;
        Double maxLng = longitude + radiusLng;
        return new LatLngBounds(new LatLng(maxLat, maxLng), new LatLng(minLat, minLng));
    }

    /**
     * 计算两点的距离
     */
    public static float calculateLineDistance(LatLng source, LatLng target) {
        double v = MapUtils.GetDistance(source.longitude, source.latitude,
                target.longitude, target.latitude);
        return (float) v;
    }


    public static void main(String[] args) {
//        LatLng source = new LatLng(39.809190999999998, 109.952392000000003, false);
//        LatLng target = new LatLng(39.809215999999999, 109.952403000000004, false);
//        float dis2 = calculateLineDistance(source, target);
//        System.out.println(dis2);

        LatLng southwest = new LatLng(Double.parseDouble(bounds.split(";")[0].split(",")[1]), Double.parseDouble(bounds.split(";")[0].split(",")[0]));
        LatLng northeast = new LatLng(Double.parseDouble(bounds.split(";")[1].split(",")[1]), Double.parseDouble(bounds.split(";")[1].split(",")[0]));
        System.out.println(southwest.toString());
    }

}