package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.AqiMapper;
import com.neusoft.aqm.po.Aqi;
import com.neusoft.aqm.service.IAqiService;
import org.springframework.stereotype.Service;

@Service
public class AqiServiceImpl extends ServiceImpl<AqiMapper, Aqi> implements IAqiService {
}
