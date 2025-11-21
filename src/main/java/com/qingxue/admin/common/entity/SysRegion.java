package com.qingxue.admin.common.entity;

import java.io.Serializable;

import lombok.Data;

/**
 * 行政区域表
 *
 * @TableName sys_region
 */
@Data
public class SysRegion implements Serializable {

    private Integer id;

    private Long areaId;

    private String areaName;

    private Long parentId;

    private Integer level;

}
