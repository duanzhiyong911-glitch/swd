package com.swd.ljdw.user;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import com.swd.ljdw.api.pojo.user.department.GetDeptIdListReqDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.MenuConstant;
import com.swd.ljdw.user.controller.DriverPunchController;
import com.swd.ljdw.user.controller.PunchRecordController;
import com.swd.ljdw.user.controller.UserOverViewController;
import com.swd.ljdw.user.entity.dto.HistoryTrajectoryDTO;
import com.swd.ljdw.user.entity.dto.res.role.GetRoleMenuResDto;
import com.swd.ljdw.user.entity.po.Department;
import com.swd.ljdw.user.entity.po.Menu;
import com.swd.ljdw.user.entity.po.RoleMenu;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.query.PunchRecordReq;
import com.swd.ljdw.user.entity.pojo.query.UserMsgDigestReq;
import com.swd.ljdw.user.entity.vo.CustomerOverviewVo;
import com.swd.ljdw.user.entity.vo.EntTypeSuperAdminRoleVo;
import com.swd.ljdw.user.entity.vo.MenuVo;
import com.swd.ljdw.user.mapper.core.DepartmentDao;
import com.swd.ljdw.user.mapper.core.MenuDao;
import com.swd.ljdw.user.mapper.core.PointCardMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.impl.MenuServiceImpl;
import com.swd.ljdw.user.service.impl.PlaceServiceImpl;
import com.swd.ljdw.user.service.impl.RoleMenuServiceImpl;
import com.swd.ljdw.user.service.impl.UserConfigServiceImpl;
import com.swd.ljdw.user.util.RedisUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@SpringBootTest(classes = UserApplication.class)
 class MenuServiceTests {
    @Autowired
    private MenuDao menuDao;

    @Autowired
    private DepartmentService departmentService;

    String path = "C:\\Users\\chenke\\Desktop\\sword\\excel\\saas权限控制.xlsx";

     void initMenu(String filePath,Integer sheetNum,int businessType){
//        Integer sheetNum = 2;
        try {
            File file2 = new File(filePath);
            FileInputStream inputStream = new FileInputStream(file2);
            Workbook wb = WorkbookFactory.create(inputStream);
            //for循环：取前N个表,下标从0开始
            Sheet sheetI = wb.getSheetAt(sheetNum);
            int cellSize = sheetI.getRow(0).getLastCellNum();//列数
            //第N+1行开始，可以通过传参，从第N+1行开始取
            List<Menu> fs = new ArrayList<>();
            for (int rowIndex = 1; rowIndex <= sheetI.getLastRowNum(); rowIndex++) {
                Row row = sheetI.getRow(rowIndex);
                if (row == null) {
                    continue;
                }
                Menu menu = new Menu();
                Cell cell0 = row.getCell(0,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                menu.setMenuId((long)Double.parseDouble(cell0.toString()));
                Cell cell1 = row.getCell(1,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                menu.setParentId((long)Double.parseDouble(cell1.toString()));
                Cell cell2 = row.getCell(2,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                Integer type=0;if(cell2.toString().equals("目录"))type=1;if(cell2.toString().equals("菜单"))type=2;if(cell2.toString().equals("按钮"))type=3;
                menu.setType(type);
                Cell cell3 = row.getCell(3,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                menu.setName(cell3==null?"":cell3.toString());
                Cell cell4 = row.getCell(4,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                menu.setUrl(cell4==null?"":cell4.toString());
                Cell cell5 = row.getCell(5,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                menu.setSort(cell5==null?0:(int)Double.parseDouble(StringUtils.isEmpty(cell5.toString())?"0":cell5.toString()));
                menu.setCreateTime(new Date());
                menu.setUpdateTime(new Date());
                menu.setBusiness(businessType);

                fs.add(menu);
            }
            insertValue(fs);
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
        }
    }

    private void insertValue( List<Menu> fs){
        for(Menu f:fs){
            menuDao.insert(f);
        }
    }

    @Test
    void initPCB(){
        initMenu(path,0,MenuConstant.ClientType.SAAS_PCB.getClientType());
    }

    @Test
     void initPCC(){
        initMenu(path,1,MenuConstant.ClientType.SAAS_PCC.getClientType());
    }

    @Test
     void initAPP(){
        initMenu(path,2,MenuConstant.ClientType.SAAS_APP.getClientType());
    }

    @Autowired
    private UserOverViewController userOverViewController;

     @Autowired
     private PlaceServiceImpl placeService;

    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private PlaceGroupService placeGroupService;
    @Autowired
    private UserConfigServiceImpl userConfigService;


    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RoleMenuServiceImpl roleMenuService;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private MenuServiceImpl menuService;
    @Autowired
    private DepartmentDao departmentDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired
    private HistoryShareService historyShareService;

    @Autowired
    private FeedbackService feedbackService;
    @Autowired
    private PointCardMapper pointCardMapper;
    @Autowired
    private RoleService roleService;

    @Test
    void getBaseSub(){

        List<GetRoleMenuResDto> roleMenuList = roleService.getRoleMenuList(null,3);

        List<EntTypeSuperAdminRoleVo> cn = roleService.getSuperAdminListOfEntType(1, "cn");


        Integer integer = pointCardMapper.updateByEntId(1L, 1, 1, 1);
        System.err.println(integer);
    }


}
