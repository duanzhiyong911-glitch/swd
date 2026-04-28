package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.res.CarGroupFind;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.CarFrontierData;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import com.swd.ljdw.device.entity.pojo.vo.CarRegionFindVO;
import com.swd.ljdw.device.service.CarRegionFindService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.util.MapUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 车辆区域查找
 */
@Api(tags = "车辆区域查找")
@RestController
@RequestMapping("/carRegionFind")
public class CarRegionFindController extends AbstractController{



    @Autowired
    private CarRegionFindService carRegionFindService;
    @Autowired
    private MachineTypeService machineTypeService;
    /**
     *  画框查车-区域查车
     *
     * @see CarRegionFindVO
     * @author saiuna
     * @Date: 2022/5/15  16:46
     */
    @ApiOperation("画框查车-区域查车")
    @ApiImplicitParam(name = "CarRegionFindVO", value = "区域查车参数")
    @PostMapping("/list")
    public JsonResult carFind(@RequestBody CarRegionFindVO req,
                              @GetSassTokenUser(required = true) TokenUser tokenUser) {
        CarGroupFind carGroupFind = carRegionFindService.carFind(req, tokenUser);
        return JsonResponseUtil.succ(carGroupFind,carGroupFind.getAllCount(),req.getPageIndex(), req.getPageSize());
    }

    /**
     * 画框查车-区域查车导出
     * @author: ldy
     * @Date: 2022/5/30  11:28
     */
    @ApiOperation(value = "画框查车-区域查车导出")
    @ApiImplicitParam(name = "CarRegionFindVO",value = "车辆区域查找vo")
    @RequestMapping(value = "/listExcel", method = {RequestMethod.GET,RequestMethod.POST})
    public void listExcel(@RequestBody CarRegionFindVO carRegionFindVO, HttpServletResponse response){
        TokenUser tokenUser = getTokenUser();
        List<List<String>> result = getListExcel(carRegionFindVO, tokenUser);
        ExportExcelUtils.exportExcelByList(response, null, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }


    /**
     * 统一获取温度统计数据， 用于导出
     * @author: saiuna
     * @Date: 2020/9/22  11:23
     */
    public List<List<String>> getListExcel(CarRegionFindVO req, TokenUser userToken){
        req.setPageIndex(1);
        req.setPageSize(1000);
        CarGroupFind carGroupFind = carRegionFindService.carFind(req, userToken);
        List<List<String>> result = new ArrayList<>(carGroupFind.getAllCars().size() + 1);
        String lang = userToken.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titles = {"序号", "设备名称","IMEI","车牌号码","型号","状态","位置"};
            List temp =  Arrays.asList(titles);
            List<String> list = new ArrayList<>(temp);
            result.add(list);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titles = {"序號", "設備名稱","IMEI","車牌號碼","型號","狀態","位置"};
            List temp =  Arrays.asList(titles);
            List<String> list = new ArrayList<>(temp);
            result.add(list);
        } else {
            String[] titles = {"number", "Device name","IMEI","License plate number","model","state","location"};
            List temp =  Arrays.asList(titles);
            List<String> list = new ArrayList<>(temp);
            result.add(list);
        }
        int j = 1;
        for (int i = 0; i < carGroupFind.getAllCars().size(); i++) {
                TreeCarFind position = carGroupFind.getAllCars().get(i);
                String[] paramArray = {j + "", position.getMachineName(),position.getImei(),position.getCarNO()};
                List tList =  Arrays.asList(paramArray);
                List<String> tempList = new ArrayList<>(tList);
                MachineType machineType=machineTypeService.getByMachineTypeId(position.getMachineType());
                tempList.add(machineType.getMachineTypeName());
                if(position.getCarStatus()!=null){
                    if(position.getCarStatus().getOnline()==1){
                        tempList.add("在线");
                    }else{
                        tempList.add("离线");
                    }
                }else{
                    tempList.add("离线");
                }
                tempList.add(MapUtils.GetURL(lang,position.getCarStatus().getLonc(), position.getCarStatus().getLatc()));
                result.add(tempList);
            j++;
        }
        return result;
    }

    /**
     * 云南边境 车辆信息数据推送第三方接口
     * @return ResponseVo
     */
    @ApiOperation(value = "云南边境 车辆信息数据推送第三方接口")
    @GetMapping(value = "/frontierCarInfoApi")
    public JsonResult frontierApi() {
        List<CarFrontierData> list= carRegionFindService.frontierApi();
        return JsonResponseUtil.succ(list,list.size());
    }


}
