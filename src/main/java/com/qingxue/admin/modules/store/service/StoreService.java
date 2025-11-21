package com.qingxue.admin.modules.store.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.Store;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.utils.SecurityUtils;
import com.qingxue.admin.modules.store.mapper.StoreMapper;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;

@Service
public class StoreService {

    @Value("${store.nearby.radius-meters:3000}")
    private Integer defaultRadiusMeters;

    @Autowired
    private StoreMapper storeMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    public List<Store> list(Map<String, Object> params) {
        return storeMapper.selectStoreList(params);
    }

    public PageResult<Store> listPage(Integer page, Integer pageSize, Map<String, Object> params) {
        PageHelper.startPage(page, pageSize);
        List<Store> list = storeMapper.selectStoreListPage(params);
        PageInfo<Store> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean create(Store store, String currentUser) {
        // 检查管理员账号是否唯一
        SysUser existingUser = sysUserMapper.selectByUsername(store.getAccount());
        if (existingUser != null) {
            throw new UsernameNotFoundException("用户名已存在");
        }

        // 判断是否需要校验附近门店
        // BigDecimal longitude = store.getLongitude();
        // BigDecimal latitude = store.getLatitude();
        // if (longitude == null || latitude == null) {
        // throw new RuntimeException("门店经度和纬度均为必填项");
        // }
        //
        // // 防止前端传 0.000000,0.000000（北京海淀原点，会导致所有门店冲突）
        // if (longitude.compareTo(BigDecimal.ZERO) == 0 && latitude.compareTo(BigDecimal.ZERO) == 0) {
        // throw new RuntimeException("门店经纬度不能为 0,0，请选择真实位置");
        // }
        //
        // // 3. 3公里范围内不能有其他门店
        // List<Store> nearbyStores = storeMapper.selectNearbyStores(
        // longitude.doubleValue(),
        // latitude.doubleValue(), defaultRadiusMeters.doubleValue());
        //
        // if (!nearbyStores.isEmpty()) {
        // throw new RuntimeException("该位置3公里范围内已存在其他门店，请重新选择位置");
        // }

        // 1. create user in sys_user
        SysUser user = new SysUser();
        String username = store.getAccount();
        user.setUsername(username);

        user.setPassword(SecurityUtils.getEncodedDefaultPassword(username));
        user.setNickName(store.getManagerName());
        user.setDeptType(2);
        user.setIsPrimary(0);
        user.setCreateBy(currentUser);
        sysUserMapper.insertUser(user);

        // 执行保存操作
        store.setUserId(user.getUserId());
        storeMapper.insertStore(store);

        sysUserMapper.updateUserDept(user.getUserId(), store.getStoreId(), user.getDeptType());

        sysUserMapper.insertUserRole(user.getUserId(), Constant.ROLE_STORE_MANAGER_ID);

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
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

    public Store getById(Long id) {
        return storeMapper.selectStoreById(id);
    }
}
