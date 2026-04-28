package com.swd.ljdw.commons.result;

/**
 * @Description
 * @Author JohnCoding
 * @Since 2021-01-15 16:17:24
 */
public interface IRemoteResult {

    Object getCode();

    Object getMsg();

    void setCode(Object code);

    void setMsg(String msg);


}
