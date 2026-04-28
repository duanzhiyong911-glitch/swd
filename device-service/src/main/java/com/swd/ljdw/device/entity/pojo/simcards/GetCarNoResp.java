package com.swd.ljdw.device.entity.pojo.simcards;

/**
 * @author LSY
 * @since 2022/8/18
 */
public class GetCarNoResp {

    private Integer code;
    private String data;
    private String result;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
