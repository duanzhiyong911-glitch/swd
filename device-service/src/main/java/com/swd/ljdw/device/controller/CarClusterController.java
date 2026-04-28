package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.pojo.CarCluster;
import com.swd.ljdw.device.entity.pojo.vo.CarClusterVo;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarClusterService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.util.cluster.ClusterOverlay;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 点聚合
 *
 * @author admin
 */

@Api(tags = "点聚合")
@RestController
@RequestMapping("/carcluster")
public class CarClusterController extends AbstractController {
    @Autowired
    private CarClusterService carClusterService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private UserService userService;
    /**
     * 每个批次数据条目
     */
    private static final int BATCH_SIZE = 10;

    @ApiOperation("获取车辆点聚合")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "subFlag", value = "1.包含 0.不包含 默认不包含下级", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "默认百度", required = false, dataType = "int"),
            @ApiImplicitParam(name = "status", value = "是否在线：1.在线 0.离线", required = false, dataType = "int"),
            @ApiImplicitParam(name = "internalStatus", value = "是不是中国区域：1.是 0.不是", required = false, dataType = "int")
    })
    @GetMapping("/getByUser")
    public JsonResult<List<CarClusterVo>> getByUser(Boolean subFlag, @RequestParam(required = false,defaultValue = "1") Integer mapType, Integer status, Integer internalStatus) {
        TokenUser tokenUser = getTokenUser();
//        List<Long> objectList = Lists.newArrayList();
//        Integer objectType = userService.getObjectList(subFlag, tokenUser, objectList);
//        List<Long> objectList = userService.getObjectListByRole(subFlag, tokenUser);
        List<CarCluster> list = carClusterService.getByUser(tokenUser, ObjectTypeEnum.ORGANIZATION.getType(), subFlag);
        if (subFlag) {
            // 包含下级时，要重新归置中心点
            list = ClusterOverlay.calculateClustersSearch(tokenUser.getEntId(), ObjectTypeEnum.ORGANIZATION.getType(), list);
        }
        List<CarClusterVo> carClusterVoList = new ArrayList<>();
        //经纬度校验
        for (CarCluster cluster : list) {
            CoordinateDto coor = calibrateService.calCoordinate(cluster.getLat(), cluster.getLon(), mapType);
            CarClusterVo carClusterVo = BeanUtil.copyProperties(cluster, CarClusterVo.class);
            carClusterVo.setLatc(coor.getLatc());
            carClusterVo.setLonc(coor.getLonc());
            if (status != null && status == 1) {
                carClusterVo.setAmount(cluster.getOnlineCount());
            } else if (status != null && status == 0) {
                carClusterVo.setAmount(cluster.getOfflineCount());
            }
            if (internalStatus != null && internalStatus == 1) {
                BigDecimal lon = BigDecimal.valueOf(cluster.getLon());
                BigDecimal lat = BigDecimal.valueOf(cluster.getLat());
                BigDecimal data1 = BigDecimal.valueOf(18.22732550455652);
                BigDecimal data2 = BigDecimal.valueOf(53.55);
                BigDecimal data3 = BigDecimal.valueOf(73.66);
                BigDecimal data4 = BigDecimal.valueOf(135.05);
                //clientType unuse中国的经纬度范围大约为：纬度3.86~53.55，经度73.66~135.05
                if (lon.compareTo(data3) > 0 && data4.compareTo(lon) > 0 && lat.compareTo(data1) > 0 && data2.compareTo(lat) > 0) {
                    if (cluster.getLat() <= 26.6553715023443 && cluster.getLon() <= 96.39102448437498) {
                    } else {
                        if (cluster.getLat() <= 42.478626937245764 && cluster.getLon() <= 78.46133698437498) {
                        } else {
                            if (cluster.getLat() >= 46.003111745342814 && cluster.getLon() >= 95.95157135937498 && cluster.getLon() <= 114.84805573437498) {
                            } else {
                                if (cluster.getLat() <= 123.59317292187498 && cluster.getLon() <= 39.017526571791954) {
                                } else {
                                    if (carClusterVo.getAmount() > 0) {
                                        carClusterVoList.add(carClusterVo);
                                    }
                                }
                            }

                        }
                    }
                }
            } else {
                if (carClusterVo.getAmount() > 0) {
                    carClusterVoList.add(carClusterVo);
                }
            }

        }
        return JsonResponseUtil.succ(carClusterVoList);
    }


}
