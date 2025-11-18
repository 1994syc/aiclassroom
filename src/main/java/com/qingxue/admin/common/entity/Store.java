package com.qingxue.admin.common.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Store implements Serializable {
    private Long storeId;
    private String storeName;
    private String managerName;
    private Long userId;
    private String account;
    private Integer status;
    private Long agentId;
    private Integer dxCount;
    private Integer xxCount;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;

    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private Date createTime;


}
