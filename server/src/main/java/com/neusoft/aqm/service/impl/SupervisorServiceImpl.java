package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.SupervisorMapper;
import com.neusoft.aqm.po.Supervisor;
import com.neusoft.aqm.service.ISupervisorService;
import org.springframework.stereotype.Service;

@Service
public class SupervisorServiceImpl extends ServiceImpl<SupervisorMapper, Supervisor> implements ISupervisorService {
    @Override
    public Supervisor login(Supervisor supervisor) {
        Supervisor db = this.baseMapper.selectByTelIdAndPassword(supervisor.getTelId(), supervisor.getPassword());
        if (db != null) db.setPassword(null);
        return db;
    }

    @Override
    public Supervisor getByTelId(String telId) {
        return this.baseMapper.selectByTelId(telId);
    }

    @Override
    public boolean saveSupervisor(Supervisor supervisor) {
        Supervisor existing = this.baseMapper.selectByTelId(supervisor.getTelId());
        if (existing != null) return false;
        return this.save(supervisor);
    }
}
