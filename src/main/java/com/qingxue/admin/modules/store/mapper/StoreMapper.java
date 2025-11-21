package com.qingxue.admin.modules.store.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.qingxue.admin.common.entity.Store;

@Mapper
public interface StoreMapper {

    List<Store> selectStoreList(Map<String, Object> params);

    List<Store> selectStoreListPage(Map<String, Object> params);

    int insertStore(Store store);

    Store selectStoreById(Long storeId);

    int updateStore(Store store);

    /**
     * 查询指定坐标点附近的门店（用于检测新增门店位置是否合法）
     *
     * @param longitude 经度
     * @param latitude 纬度
     * @return 附近的门店列表
     */
    List<Store> selectNearbyStores(@Param("longitude") Double longitude, @Param("latitude") Double latitude,
        @Param("radius") Double radius);
}
