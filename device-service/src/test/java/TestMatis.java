import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.config.IotLinkProperties;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.statistical.RemoteService;
import com.swd.ljdw.device.service.statistical.RemoteServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description TestMatis
 * @Author wangyi
 * @Date 2025-01-15
 */
@SpringBootTest(classes = DeviceApplication.class)
public class TestMatis {
    
    @Autowired
    private CarDao carDao;

    @Test
    public void test(){
        String sql = "select tcar.carId,\n" +
                "\t\t\t   tcar.machineName,\n" +
                "\t\t\t   tcar.imei,\n" +
                "\t\t\t   tcar.machineType,\n" +
                "\t\t\t   tcar.carNO,\n" +
                "\t\t\t   tcar.fuelConsumption,\n" +
                "\t\t\t   tcar.simNO,\n" +
                "\t\t\t   tcar.serviceState,\n" +
                "\t\t\t   tcargroup.name as groupName,\n" +
                "\t\t\t   tcar.activeTime,\n" +
                "\t\t\t   tcar.serviceTime,\n" +
                "\t\t\t   tcar.customExpireTime,\n" +
                "\t\t\t   t_saas_car_version.version_id,\n" +
                "\t\t\t   t_saas_car_version.lifetime,\n" +
                "\t\t\t   tcar.carType,\n" +
                "\t\t\t   tcar.remark,\n" +
                "\t\t\t   tcar.saleTime,\n" +
                "\t\t\t   tcar.joinTime\n" +
                "\t\tfrom tcar\n" +
                "\t\t\t\t left join t_saas_car_version on tcar.carId = t_saas_car_version.car_id and t_saas_car_version.deleted = 0\n" +
                "\t\t\t\t left join tcargroup on tcar.carGroupId = tcargroup.carGroupId\n" +
                "\t\t\t\t left join t_enterprise_join e on tcar.ent_id = e.ent_id\n" +
                "\t\twhere tcar.ent_id = 1\n" +
                "\t\torder by e.ent_id\n" +
                "\t\tLIMIT 20";
        System.out.println(carDao.testMabtis(sql));
    }


    @Resource
    private IotLinkProperties iotLinkProperties;
    @Resource
    private RemoteServiceImpl remoteService;

    @Test
    public void test2(){

        System.out.println(JSON.toJSONString(iotLinkProperties));

        String token = remoteService.getToken();

        System.out.println(token);
        List<String> dataUsageIccIds = remoteService.getDataUsageIccIds(Arrays.asList("898604351918C1261159"), DateUtil.beginOfMonth(new Date()));

        System.out.println(dataUsageIccIds);

    }

}
