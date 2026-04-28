package com.swd.ljdw.alarm;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.function.pack.FunctionPackageServiceApplication;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.vo.UrlsFunctionRedisCacheVo;
import com.swd.ljdw.function.pack.mapper.core.FunctionMapper;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.service.impl.FunctionServiceImpl;
import com.swd.ljdw.function.pack.util.RedisUtils;
import com.swd.ljdw.function.pack.util.StringUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@SpringBootTest(classes = FunctionPackageServiceApplication.class)
class FunctionClientPackageServiceApplicationTests {
    @Autowired
    private FunctionMapper functionMapper;

    public void initData(String filePath) {
        Integer sheetNum = 2;
        try {
            File file2 = new File(filePath);
            FileInputStream inputStream = new FileInputStream(file2);
            Workbook wb = WorkbookFactory.create(inputStream);
            List<List<List<String>>> lists = new ArrayList<>();
            //for循环：取前N个表,下标从0开始
            Sheet sheetI = wb.getSheetAt(sheetNum);
            int cellSize = sheetI.getRow(0).getLastCellNum();//列数
            //第N+1行开始，可以通过传参，从第N+1行开始取
            List<Function> fs = new ArrayList<>();
            for (int rowIndex = 1; rowIndex <= sheetI.getLastRowNum(); rowIndex++) {
                Row row = sheetI.getRow(rowIndex);
                if (row == null) {
                    continue;
                }
                Function function = new Function();
                Cell cell0 = row.getCell(0,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                function.setFuncId((long)Double.parseDouble(cell0.toString()));
                function.setFuncName(row.getCell(1,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).toString());
                Cell cell2 = row.getCell(2,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                function.setGroupName(cell2==null?"":cell2.toString());
                Cell cell3 = row.getCell(3,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                function.setUrl(cell3==null?"":cell3.toString());
                int rule = row.getCell(4,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).toString().equals("按用户管控")?2:1;
                function.setRule(rule);
//                function.setCatalog(row.getCell(5,Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).toString());
                function.setCreateTime(new Date());
                function.setUpdateTime(new Date());
                function.setBuzType(1);
                function.setParentId(0L);
                String code = StringUtil.getStringRandom(4);
                function.setFuncCode(code);
                fs.add(function);
            }
            insertValue(fs);
        } catch (Exception e) {
              System.out.println(e.getLocalizedMessage());
        }

    }

    private void insertValue( List<Function> fs){
       for(Function f:fs){
           functionMapper.insert(f);
       }
    }

    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FunctionServiceImpl functionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private EnterpriseService enterpriseService;

    @Test
    void contextLoads() {

        List<EnterpriseDTO> parentEntListById = enterpriseService.getParentEntListById(1803665679623127040L);
        System.err.println(parentEntListById);

        Set<Object> saas1 = redisUtils.sGet(RedisConstant.getEntAllEnterpriseKey(1807959416184504320L));
        Set<Object> saas3 = redisUtils.sGet(RedisConstant.getEntSubEnterpriseKey(1807959416184504320L));
        System.err.println(saas1);
        Set<Object> saas2 = redisUtils.sGet(RedisConstant.getEntAllEnterpriseKey(1L));
        System.err.println(saas2);

        Set<Object> saas_urls_function_all = redisUtils.sGet("saas_urls_function_all");
        System.err.println(saas_urls_function_all);

        List<Function> functionList = functionService.list();
        if (CollectionUtils.isEmpty(functionList)){
            return;
        }
        List<String> funRedisStrList = functionList.stream().map(fun -> JSON.toJSONString(
                new UrlsFunctionRedisCacheVo(fun.getFuncId(), fun.getUrl(), fun.getRule()))
        ).collect(Collectors.toList());
//        redisUtils.del(RedisConstant.getSassUrlsFunctionAllKey());
//        redisUtils.lSet(RedisConstant.getSassUrlsFunctionAllKey(), funRedisStrList.toArray(new String[0]));
        List<Object> urlsFunctionList = redisUtils.lGet(RedisConstant.getSassUrlsFunctionAllKey(), 0, -1);
        long l = redisUtils.lGetListSize(RedisConstant.getSassUrlsFunctionAllKey());
        System.err.println(l);
    }

    @Test
    void initToBFunctions() {
         String path = "C:\\Users\\chenke\\Desktop\\sword\\excel\\saas权限控制.xlsx";
         initData(path);
    }

}
