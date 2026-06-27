package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.Aqi;
import com.neusoft.aqm.service.IAqiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/aqi")
public class AqiController {

    @Autowired
    private IAqiService aqiService;

    /** List all AQI levels (POST - for Grid, returns raw array) */
    @PostMapping("/listAqiAll")
    public List<Aqi> listAqiAll() {
        return aqiService.list();
    }

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Aqi> list = aqiService.list();
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无AQI数据"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/getById")
    public Map<String, Object> getById(@RequestParam Integer aqiId) {
        Map<String, Object> result = new HashMap<>();
        Aqi aqi = aqiService.getById(aqiId);
        if (aqi != null) {
            result.put("code", 1); result.put("msg", null); result.put("data", aqi);
        } else {
            result.put("code", 0); result.put("msg", "未找到该AQI级别"); result.put("data", null);
        }
        return result;
    }
}
