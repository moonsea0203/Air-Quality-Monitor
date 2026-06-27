package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.AdminsMapper;
import com.neusoft.aqm.po.Admins;
import com.neusoft.aqm.service.IAdminsService;
import org.springframework.stereotype.Service;

@Service
public class AdminsServiceImpl extends ServiceImpl<AdminsMapper, Admins> implements IAdminsService {
    @Override
    public Admins login(Admins admins) {
        Admins dbAdmins = this.baseMapper.selectByAdminCode(admins.getAdminCode());
        if (dbAdmins == null) return null;
        // Simple plaintext comparison (matches seed data)
        if (!admins.getPassword().equals(dbAdmins.getPassword())) return null;
        dbAdmins.setPassword(null);
        return dbAdmins;
    }
}
