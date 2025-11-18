package com.qingxue.admin.common.entity;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 行政区域表
 *
 * @TableName sys_region
 */
@Data
public class SysRegion implements Serializable {

    @NotNull(message = "[]不能为空")
    private Integer id;

    @NotNull(message = "[]不能为空")
    private Long areaId;

    @NotBlank(message = "[]不能为空")
    private String areaName;

    private Long parentId;

    private Integer level;

}
