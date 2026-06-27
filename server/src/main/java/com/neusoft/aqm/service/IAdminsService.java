package com.neusoft.aqm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.aqm.po.Admins;

public interface IAdminsService extends IService<Admins> {
    Admins login(Admins admins);
}
