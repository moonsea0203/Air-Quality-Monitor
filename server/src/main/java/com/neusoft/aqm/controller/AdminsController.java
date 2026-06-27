package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.Admins;
import com.neusoft.aqm.service.IAdminsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AdminsController {

    @Autowired
    private IAdminsService adminsService;

    /** Admin frontend login (compatible with Admin Login.vue) */
    @PostMapping("/admin/login")
    public Map<String, Object> adminLogin(@RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            result.put("code", 200);
            result.put("message", "账号或密码不能为空");
            result.put("data", null);
            return result;
        }
        Admins admins = new Admins();
        admins.setAdminCode(username);
        admins.setPassword(password);
        Admins loginAdmins = adminsService.login(admins);
        if (loginAdmins != null) {
            result.put("code", 200);
            result.put("message", "登录成功");
            result.put("data", loginAdmins);
        } else {
            result.put("code", 500);
            result.put("message", "用户名或密码错误");
            result.put("data", null);
        }
        return result;
    }

    /** Original backend login endpoint */
    @PostMapping("/admins/getAdminsByCodeByPass")
    public Map<String, Object> getAdminsByCodeByPass(@RequestBody Admins admins) {
        Map<String, Object> result = new HashMap<>();
        if (admins.getAdminCode() == null || admins.getAdminCode().isEmpty()
                || admins.getPassword() == null || admins.getPassword().isEmpty()) {
            result.put("code", 0);
            result.put("msg", "账号或密码不能为空");
            result.put("data", null);
            return result;
        }
        Admins loginAdmins = adminsService.login(admins);
        if (loginAdmins != null) {
            result.put("code", 1);
            result.put("msg", null);
            result.put("data", loginAdmins);
        } else {
            result.put("code", 0);
            result.put("msg", "账号或密码错误");
            result.put("data", null);
        }
        return result;
    }
}
