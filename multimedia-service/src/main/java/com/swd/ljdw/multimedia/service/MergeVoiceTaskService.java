package com.swd.ljdw.multimedia.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskCreateDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskDelDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceTaskListDto;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;


import java.util.Map;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ch
 * @since 2024-09-02
 */
public interface MergeVoiceTaskService extends IService<MergeVoiceTaskEntity> {

    boolean createTask(MergeVoiceTaskCreateDto params, User user);

    int hardDeleteById(Map<String,Object> params);

    boolean del(MergeVoiceTaskDelDto params, User user);

    boolean cancelAndDel(MergeVoiceTaskDelDto params, User user);

    PageDTO<MergeVoiceTaskEntity> listByPage(MergeVoiceTaskListDto params, User user);
}
