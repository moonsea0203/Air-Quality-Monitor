package com.neusoft.aqm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.aqm.po.Supervisor;

public interface ISupervisorService extends IService<Supervisor> {
    Supervisor login(Supervisor supervisor);
    Supervisor getByTelId(String telId);
    boolean saveSupervisor(Supervisor supervisor);
}
