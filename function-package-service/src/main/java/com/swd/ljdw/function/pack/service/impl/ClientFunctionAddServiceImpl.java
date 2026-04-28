package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.pojo.ClientFunctionAdd;
import com.swd.ljdw.function.pack.entity.pojo.ToClientCarFunction;
import com.swd.ljdw.function.pack.mapper.core.ClientFunctionAddDao;
import com.swd.ljdw.function.pack.service.ClientFunctionAddService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author yanzu
 * @description 增加型服务
 * @create 2023-08-09 20:50
 **/
@Service
public class ClientFunctionAddServiceImpl extends ServiceImpl<ClientFunctionAddDao, ClientFunctionAdd> implements ClientFunctionAddService {

    @Autowired
    private ClientFunctionAddDao clientFunctionAddDao;

    @Override
    public List<ClientFunctionAdd> selectFuncList(Long carId, Long funcId) {
        Date date = DateTimeUtil.getUTCDate();
        LambdaQueryWrapper<ClientFunctionAdd> query = Wrappers.lambdaQuery(ClientFunctionAdd.class)
                .eq(ClientFunctionAdd::getCarId, carId)
                .eq(ClientFunctionAdd::getFuncId, funcId)
                .lt(ClientFunctionAdd::getValidTime, date)
                .gt(ClientFunctionAdd::getExpireTime, date);
        List<ClientFunctionAdd> list = clientFunctionAddDao.selectList(query);
        return list;
    }
}
