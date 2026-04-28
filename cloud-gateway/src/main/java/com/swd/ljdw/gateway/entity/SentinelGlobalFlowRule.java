package com.swd.ljdw.gateway.entity;

import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import lombok.Data;

@Data
public class SentinelGlobalFlowRule extends FlowRule {

    private Long dayReqLimit;
}
