package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.mapper.core.ClientFunctionServerTimeMapper;
import com.swd.ljdw.function.pack.service.feign.ClientExpirePositionService;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import com.swd.ljdw.function.pack.service.FunctionServerTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @ClassName ClientFunctionServerTimeServiceImpl
 * @Author wuyz
 * @Date 2023/6/15 17:19
 **/
@Service
public class FunctionServerTimeServiceImpl extends ServiceImpl<ClientFunctionServerTimeMapper, ClientFunctionServerTime> implements FunctionServerTimeService {

    @Autowired
    private ClientFunctionServerTimeMapper clientFunctionServerTimeMapper;

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Autowired
    private ClientExpirePositionService clientExpirePositionService;

    @Override
    public Long selectServiceExpire(Long carId, Long funcId, String dateTime) {
        return clientFunctionServerTimeMapper.selectServiceExpire(carId, funcId, dateTime);
    }

    @Override
    public void updateRelateStatus(Long deviceId) {
        ClientUserRelate userRelate = clientUserRelateService.selectUserIdByDeviceId(deviceId);
        if (YesOrNoConstant.YES.compareTo(userRelate.getEffectiveness()) == 0){
            List<Long> list = clientUserRelateService.selectAllRelateIdByUserId(userRelate.getUserId());
            //恢复生效状态
            clientUserRelateService.updateEffectiveness(list,YesOrNoConstant.NO);
            //删除最后定位信息
            deleteExpirePositionByRelateIds(list);
        }
    }

    private void deleteExpirePositionByRelateIds(List<Long> list) {
        clientExpirePositionService.delete(list);
    }

    @Override
    public List<Long> selectEffectiveDevice(Set<Long> carIds, Long funcId, String dateTime) {
        return clientFunctionServerTimeMapper.selectEffectiveDevice(carIds, funcId, dateTime);
    }

}
