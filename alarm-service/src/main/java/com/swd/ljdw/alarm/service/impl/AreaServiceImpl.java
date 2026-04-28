package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.po.Area;
import com.swd.ljdw.alarm.mapper.core.AreaMapper;
import com.swd.ljdw.alarm.service.AreaService;
import com.swd.ljdw.alarm.util.GaoDeMapUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 *
 * @author: saiuna
 * @Date: 2020/11/30  18:07
 */
@Service
public class AreaServiceImpl implements AreaService {

    @Autowired
    private AreaMapper areaMapper;

    @Override
    public void insert(Area area) {
        areaMapper.insert(area);
    }

    @Override
    public List<Area> getByLevel(Integer level) {
        return areaMapper.getByLevel(level);
    }

    @Override
    public Area getByCode(String adcode) {
        return areaMapper.getByCode(adcode);
    }

    @Override
    public List<Area> getByParentCode(String parent) {
        return areaMapper.getByParentCode(parent);
    }

    @Override
    public List<Area> getBaseByMap(Map<String, Object> map) {
        return areaMapper.getBaseByMap(map);
    }

    @Override
    public List<Area> getTree(Map<String, Object> map) {
        List<Area> areaList = areaMapper.getAll();

        //以省作为根节点
        List<Area> root = new ArrayList<>();

        System.out.println("原始大小---------" +  areaList.size());

        Iterator<Area> it = areaList.iterator();
        while (it.hasNext()) {
            Area area = it.next();
            if (area.getLevel() == 1) {
                root.add(area);
            }
        }

        list2Tree(root, areaList);
        return root;
    }

    @Override
    public void getGaoDeAreaFence() {

        List<Area> areaList = areaMapper.getAll();
        for (Area area : areaList) {
            GaoDeMapUtil.gentorFile(area.getAdcode());
        }


    }

    @Override
    public List<Area> queryRecursiveByCode(String adcode) {
        return areaMapper.queryRecursiveByCode(adcode);
    }

    private void list2Tree(List<Area> root, List<Area> areaList) {

        for (Area area : root) {
            List<Area> child =  findChildren(area, areaList);
            area.setChildren(child);
        }
    }

    private List<Area> findChildren(Area root, List<Area> areaList) {
        List<Area> childrenList = new ArrayList<>();
        Integer level = root.getLevel();
        if (level == 3) {
            return childrenList;
        }

        for (Area area : areaList) {
            if (root.getAdcode().equals(area.getParent())) {
                findChildren(area, childrenList);
            }
        }
        return childrenList;
    }
}
