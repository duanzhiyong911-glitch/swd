package com.swd.ljdw.device.entity.pojo.business;

/**
 * 统计 key-value
 * @author: saiuna
 * @Date: 2020/12/17  14:25
 */
public class ChartDto {

    private Object name;

    private Object value;

    public ChartDto() {
    }

    public ChartDto(Object name, Object value) {
        this.name = name;
        this.value = value;
    }

    public Object getName() {
        return name;
    }

    public void setName(Object name) {
        this.name = name;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("ChartDto{");
        sb.append("name=").append(name.toString());
        sb.append(", value=").append(value.toString());
        sb.append('}');
        return sb.toString();
    }
}
