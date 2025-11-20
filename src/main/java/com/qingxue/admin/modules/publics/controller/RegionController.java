package com.qingxue.admin.modules.publics.controller;

import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.SysRegion;
import com.qingxue.admin.modules.publics.mapper.SysRegionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 代码描述: 行政区接口
 * Company: 北京执象科技有限公司
 *
 * @author ShiYongChuang
 * @since 2025/11/17 10:30
 */

@RestController
@RequestMapping("/api/region")
public class RegionController {

    @Autowired
    private SysRegionMapper sysRegionMapper;

    /**
     * 根据条件查询区域列表
     * 1. 无参数时返回所有省和直辖市列表
     * 2. 传省/直辖市id时返回省内所有市列表
     * 3. 传市id时返回市内所有区列表
     *
     * @param id 父级区域ID（可选）
     * @return 区域列表
     */
    @GetMapping("/list")
    public ApiResponse<List<SysRegion>> list(@RequestParam(required = false) Long id) {
        if (id == null) {
            // 无参数，返回所有省和直辖市列表
            return ApiResponse.success(sysRegionMapper.selectProvinces());
        } else {
            // 有参数，根据父级ID查询子区域列表
            return ApiResponse.success(sysRegionMapper.selectByParentId(id));
        }
    }

}
