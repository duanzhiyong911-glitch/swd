package com.swd.ljdw.base.core.model;

public class TraceId {

    protected String traceId;

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
        // TraceIdUtils.withSpanInScope(traceId);
    }
}
