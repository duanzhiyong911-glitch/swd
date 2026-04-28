package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.controller.MenuController;
import com.swd.ljdw.user.entity.dto.req.MenuTreeReq;
import com.swd.ljdw.user.entity.vo.MenuTreeVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * @author xJh
 * @date 2026/1/20
 **/
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
public class MenuTest {

    @Autowired
    private MenuService menuService;

    @Autowired
    private MenuController menuController;

    @Test
    public void test() {
        MenuTreeReq menuTreeReq = new MenuTreeReq();
        menuTreeReq.setLang("en");
        JsonResult<List<MenuTreeVo>> menuTree = menuController.getMenuTree(menuTreeReq);
        List<MenuTreeVo> cn = menuTree.getData();
        log.info(cn.toString());
    }

}
