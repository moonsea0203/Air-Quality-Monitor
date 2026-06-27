package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.Supervisor;
import com.neusoft.aqm.service.ISupervisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/supervisor")
public class SupervisorController {

    @Autowired
    private ISupervisorService supervisorService;

    @PostMapping("/getSupervisorByldByPass")
    public Map<String, Object> login(@RequestBody Supervisor supervisor) {
        Map<String, Object> result = new HashMap<>();
        if (supervisor.getTelId() == null || supervisor.getTelId().isEmpty()
                || supervisor.getPassword() == null || supervisor.getPassword().isEmpty()) {
            result.put("code", 0); result.put("msg", "手机号或密码不能为空"); result.put("data", null);
            return result;
        }
        Supervisor loginSupervisor = supervisorService.login(supervisor);
        if (loginSupervisor != null) {
            result.put("code", 1); result.put("msg", null); result.put("data", loginSupervisor);
        } else {
            result.put("code", 0); result.put("msg", "手机号或密码错误"); result.put("data", null);
        }
        return result;
    }

    @PostMapping("/saveSupervisor")
    public Map<String, Object> register(@RequestBody Supervisor supervisor) {
        Map<String, Object> result = new HashMap<>();
        if (supervisor.getTelId() == null || supervisor.getTelId().isEmpty()
                || supervisor.getPassword() == null || supervisor.getPassword().isEmpty()
                || supervisor.getRealName() == null || supervisor.getRealName().isEmpty()) {
            result.put("code", 0); result.put("msg", "手机号、密码、姓名不能为空"); result.put("data", null);
            return result;
        }
        boolean success = supervisorService.saveSupervisor(supervisor);
        if (success) {
            result.put("code", 1); result.put("msg", "注册成功"); result.put("data", supervisor);
        } else {
            result.put("code", 0); result.put("msg", "手机号已存在"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/getSupervisorByld")
    public Map<String, Object> getByTelId(@RequestParam String telId) {
        Map<String, Object> result = new HashMap<>();
        Supervisor supervisor = supervisorService.getByTelId(telId);
        if (supervisor != null) {
            supervisor.setPassword(null);
            result.put("code", 1); result.put("msg", "手机号已注册"); result.put("data", supervisor);
        } else {
            result.put("code", 0); result.put("msg", "手机号未注册"); result.put("data", null);
        }
        return result;
    }
}
