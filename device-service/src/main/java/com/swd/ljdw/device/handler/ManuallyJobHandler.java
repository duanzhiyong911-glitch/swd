package com.swd.ljdw.device.handler;

import org.springframework.beans.factory.InitializingBean;



/**
 * 手动触发执行job定时器
 * @author Mayn
 */
public interface ManuallyJobHandler extends InitializingBean {

	void manuallyTrigger(String extendField);
}
