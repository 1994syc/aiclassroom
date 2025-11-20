package com.qingxue.admin.common;

import lombok.Data;

public class DataScopeContext {
    private static final ThreadLocal<DataScopeHolder> HOLDER = new ThreadLocal<>();

    public static void set(DataScopeHolder holder) {
        HOLDER.set(holder);
    }

    public static DataScopeHolder get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    @Data
    public static class DataScopeHolder {
        private String tableAlias;      // 表别名，如 "a."
        private String provinceCode;
        private String cityCode;
        private String districtCode;
        private Long storeId;         // 门店管理员专用
    }
}
