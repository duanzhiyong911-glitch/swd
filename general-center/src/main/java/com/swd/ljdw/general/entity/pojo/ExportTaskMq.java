package com.swd.ljdw.general.entity.pojo;

import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class ExportTaskMq {

    private ExportTask exportTask;

    private TokenUser user;

}
