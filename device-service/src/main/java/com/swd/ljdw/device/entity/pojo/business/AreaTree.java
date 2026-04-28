package com.swd.ljdw.device.entity.pojo.business;

import java.awt.geom.Area;
import java.util.List;

/**
 * 书
 * @author: saiuna
 * @Date: 2020/12/1  14:39
 */
public class AreaTree {

    private Area area;

    private List<Area> children;

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public List<Area> getChildren() {
        return children;
    }

    public void setChildren(List<Area> children) {
        this.children = children;
    }
}
