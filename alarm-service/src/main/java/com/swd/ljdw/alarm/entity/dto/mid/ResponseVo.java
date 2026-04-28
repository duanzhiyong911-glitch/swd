package com.swd.ljdw.alarm.entity.dto.mid;

import java.io.Serializable;

/**
 * 接口返回实体
 * @author LiuYadai 2023年1月12日17:54:18
 */
public class ResponseVo implements Serializable {

    /**
     * 结果：1成功，0失败
     */
    private Integer ret;

    /**
     * 返回消息
     */
    private String msg;

    public Integer getRet() {
        return ret;
    }

    public void setRet(Integer ret) {
        this.ret = ret;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "ResponseVo{" +
                "ret=" + ret +
                ", msg='" + msg + '\'' +
                '}';
    }
}
