package com.qingxue.admin.modules.store.domain;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class Store {
    private Long storeId;
    private String storeName;
    private String managerName;
    private Long userId;
    private String account;
    private Integer status;
    private Long agentId;
    private Integer dxCount;
    private Integer xxCount;
    private BigDecimal longitude;
    private BigDecimal latitude;
}
