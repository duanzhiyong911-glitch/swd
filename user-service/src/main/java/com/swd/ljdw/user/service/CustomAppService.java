package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppDTO;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppListQueryDTO;
import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import com.swd.ljdw.user.entity.vo.CustomAppInfoVO;
import com.swd.ljdw.user.entity.vo.CustomAppListVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_custom_app(定制应用配置表)】的数据库操作Service
* @createDate 2025-10-31 10:33:01
*/
public interface CustomAppService extends IService<CustomApp> {
    void save(CustomAppDTO dto);

    void update(CustomAppDTO dto);

    void publish(CustomAppDTO dto);

    void removeById(Long id);

    Page<CustomAppListVO> listCustomApps(CustomAppListQueryDTO query);

    CustomApp getAppInfoByEntId(Long entId);

    List<CustomApp> getAppInfoByEntIds(List<Long> entIds);

    CustomAppInfoVO getInfo(Long id);

    CustomAppInfoVO getAppInfo(Long entId);

    CustomAppInfoVO getPcInfo(String domainName);

    String uploadFile(MultipartFile file, Integer uploadType);

}
