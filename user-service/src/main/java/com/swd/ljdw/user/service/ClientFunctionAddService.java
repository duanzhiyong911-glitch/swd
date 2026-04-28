package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.ClientFunctionAdd;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionAddService {

    List<ClientFunctionAdd> selectFuncList(Long carId, Long funcId);

}
