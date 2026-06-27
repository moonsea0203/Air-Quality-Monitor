package com.neusoft.aqm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.aqm.po.Supervisor;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SupervisorMapper extends BaseMapper<Supervisor> {
    Supervisor selectByTelIdAndPassword(String telId, String password);
    Supervisor selectByTelId(String telId);
}
