package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.AqiFeedbackMapper;
import com.neusoft.aqm.po.AqiFeedback;
import com.neusoft.aqm.service.IAqiFeedbackService;
import org.springframework.stereotype.Service;

@Service
public class AqiFeedbackServiceImpl extends ServiceImpl<AqiFeedbackMapper, AqiFeedback> implements IAqiFeedbackService {
}
