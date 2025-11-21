package com.qingxue.admin.modules.publics.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.qingxue.admin.common.entity.SysRegion;

/**
 * @author sycsy
 * @description 针对表【sys_region(行政区域表)】的数据库操作Mapper
 * @createDate 2025-11-18 10:23:33
 * @Entity generator.domain.SysRegion
 */
@Mapper
public interface SysRegionMapper {

    SysRegion selectByPrimaryKey(Long id);

    /**
     * 查询所有省份和直辖市
     *
     * @return 省份和直辖市列表
     */
    List<SysRegion> selectProvinces();

    /**
     * 根据父级ID查询子区域列表
     *
     * @param parentId 父级ID
     * @return 子区域列表
     */
    List<SysRegion> selectByParentId(@Param("parentId") Long parentId);

}
