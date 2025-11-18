package com.qingxue.admin.modules.store.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.Store;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.utils.SecurityUtil;
import com.qingxue.admin.modules.store.mapper.StoreMapper;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StoreService {

    @Autowired
    private StoreMapper storeMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SecurityUtil securityUtil;

    public List<Store> list(Map<String, Object> params) {
        return storeMapper.selectStoreList(params);
    }

    public PageResult<Store> listPage(Integer page, Integer pageSize, Map<String, Object> params) {
        PageHelper.startPage(page, pageSize);
        List<Store> list = storeMapper.selectStoreList(params);
        PageInfo<Store> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    public boolean save(Store store, String currentUser) {
        // 检查管理员账号是否唯一
        SysUser existingUser = sysUserMapper.selectByUsername(store.getAccount());
        if (existingUser != null) {
            throw new UsernameNotFoundException("用户名已存在");
        }

        //根据新增的经纬度, 查询周围3公里是否有其他门店的位置，如果存在则新增失败，返回提示。(代码计算或mysql计算都可以，能实现就行)
        if (store.getLongitude() != null || store.getLatitude() != null) {
            throw new RuntimeException("经纬度参数为空");
        }
        List<Store> nearbyStores = storeMapper.selectNearbyStores(
                store.getLongitude().doubleValue(),
                store.getLatitude().doubleValue());
        if (!nearbyStores.isEmpty()) {
            throw new RuntimeException("该位置3公里范围内已存在其他门店，请重新选择位置");
        }

        // 1. create user in sys_user
        SysUser user = new SysUser();
        String username = store.getAccount();
        user.setUsername(username);
        user.setPassword(securityUtil.getDefaultPassword(username));
        user.setNickName(store.getManagerName());
        user.setDeptType(2);
        user.setIsPrimary(0);
        user.setCreateBy(currentUser);
        sysUserMapper.insertUser(user);

        // 执行保存操作
        store.setUserId(user.getUserId());
        storeMapper.insertStore(store);
        return true;
    }

    public boolean update(Store store) {
        // 查询原始门店信息
        Store originalStore = storeMapper.selectStoreById(store.getStoreId());
        if (originalStore == null) {
            throw new RuntimeException("未查到门店信息");
        }

        // 更新门店信息
        storeMapper.updateStore(store);
        return true;
    }

}
