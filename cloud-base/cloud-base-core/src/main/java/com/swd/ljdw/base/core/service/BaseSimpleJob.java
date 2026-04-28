package com.swd.ljdw.base.core.service;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.dangdang.ddframe.job.api.simple.SimpleJob;

public abstract class BaseSimpleJob extends BaseElasticJob implements SimpleJob {

    @Override
    public void execute(ShardingContext shardingContext) {
        doExecute(shardingContext);
    }

    // 模板方法，子类必须实现这个方法
    protected abstract void doExecute(ShardingContext shardingContext);
}
