package com.qingxue.admin.aop;
import com.qingxue.admin.common.utils.JwtUtil;
import com.qingxue.admin.common.utils.RedisService;
import com.qingxue.admin.modules.agent.domain.Agent;
import com.qingxue.admin.modules.agent.mapper.AgentMapper;
import com.qingxue.admin.modules.system.domain.SysRole;
import com.qingxue.admin.modules.system.domain.SysUser;
import com.qingxue.admin.modules.system.mapper.SysRoleMapper;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
@Aspect
@Component
public class DataScopeAspect {
    private static final ThreadLocal<String> DATA_SCOPE = new ThreadLocal<>();
    @Autowired private HttpServletRequest request;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private RedisService redisService;
    @Autowired private SysUserMapper userMapper;
    @Autowired private SysRoleMapper roleMapper;
    @Autowired private AgentMapper agentMapper;

    public static String getDataScope(){ return DATA_SCOPE.get(); }
    public static void clear(){ DATA_SCOPE.remove(); }

    @Around("@annotation(com.qingxue.admin.annotation.DataScope)") 
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        try {
            String auth = request.getHeader("Authorization");
            if(auth!=null && auth.startsWith("Bearer ")) {
                String token = auth.substring(7);
                Long uid = jwtUtil.getUserId(token);
                if(uid!=null) {
                    // Try get roles from DB (one primary role expected)
                    SysUser u = userMapper.selectById(uid);
                    if(u!=null) {
                        Long deptId = u.getDeptId();
                        // get user's primary role
                        java.util.List<SysRole> roles = roleMapper.selectRolesByUserId(uid);
                        String roleKey = (roles!=null && !roles.isEmpty())?roles.get(0).getRoleKey():null;
                        if(roleKey==null) { DATA_SCOPE.set(" AND 1=2"); }
                        else if(roleKey.equals("ROLE_ADMIN")) { DATA_SCOPE.set(""); }
                        else if(roleKey.equals("ROLE_STORE_MANAGER")) {
                            // store manager -> only see own store (deptId expected to be store_id)
                            if(deptId!=null) DATA_SCOPE.set(" AND t_store.store_id = " + deptId);
                            else DATA_SCOPE.set(" AND 1=2");
                        } else if(roleKey.equals("ROLE_AGENT_PROVINCE")) {
                            Agent a = agentMapper.selectById(deptId);
                            if(a!=null && a.getProvinceCode()!=null) DATA_SCOPE.set(" AND t_store.province_code = '"+a.getProvinceCode()+"'");
                            else DATA_SCOPE.set(" AND 1=2");
                        } else if(roleKey.equals("ROLE_AGENT_CITY")) {
                            Agent a = agentMapper.selectById(deptId);
                            if(a!=null && a.getCityCode()!=null) DATA_SCOPE.set(" AND t_store.city_code = '"+a.getCityCode()+"'");
                            else DATA_SCOPE.set(" AND 1=2");
                        } else if(roleKey.equals("ROLE_AGENT_DISTRICT")) {
                            Agent a = agentMapper.selectById(deptId);
                            if(a!=null && a.getDistrictCode()!=null) DATA_SCOPE.set(" AND t_store.district_code = '"+a.getDistrictCode()+"'");
                            else DATA_SCOPE.set(" AND 1=2");
                        } else {
                            DATA_SCOPE.set(" AND 1=2");
                        }
                    } else {
                        DATA_SCOPE.set(" AND 1=2");
                    }
                }
            }
            return pjp.proceed();
        } finally {
            clear();
        }
    }
}
