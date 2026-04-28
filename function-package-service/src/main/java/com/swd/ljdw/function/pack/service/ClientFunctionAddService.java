package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.ClientFunctionAdd;

import java.util.List;

/**
 * @author yanzu
 * @description 增加型服务
 * @create 2023-08-09 20:49
 **/
public interface ClientFunctionAddService extends IService<ClientFunctionAdd> {
    List<ClientFunctionAdd> selectFuncList(Long carId, Long funcId);
}
