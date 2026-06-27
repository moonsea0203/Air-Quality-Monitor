package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.*;
import com.neusoft.aqm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/aqiFeedback")
public class AqiFeedbackController {

    @Autowired private IAqiFeedbackService aqiFeedbackService;
    @Autowired private ISupervisorService supervisorService;
    @Autowired private IGridProvinceService gridProvinceService;
    @Autowired private IGridCityService gridCityService;
    @Autowired private IGridMemberService gridMemberService;
    @Autowired private IAqiService aqiService;

    /** List all feedbacks (GET) */
    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<AqiFeedback> list = aqiFeedbackService.list();
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无反馈数据"); result.put("data", null);
        }
        return result;
    }

    /** List all feedbacks (POST - for Grid compatibility) */
    @PostMapping("/list")
    public Map<String, Object> listPost() { return list(); }

    /** Get feedback by ID with rich nested data (POST - for Grid compatibility) */
    @PostMapping("/getAqiFeedbackById")
    public Map<String, Object> getAqiFeedbackById(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        Integer afId = body.get("afId") != null ? Integer.valueOf(body.get("afId").toString()) : null;
        if (afId == null) {
            result.put("code", 0); result.put("msg", "参数afId不能为空"); result.put("data", null);
            return result;
        }
        AqiFeedback feedback = aqiFeedbackService.getById(afId);
        if (feedback == null) {
            result.put("provinceId", 0);
            return result;
        }
        // Build rich response with joined data
        result.put("afId", feedback.getAfId());
        result.put("telId", feedback.getTelId());
        result.put("provinceId", feedback.getProvinceId());
        result.put("cityId", feedback.getCityId());
        result.put("address", feedback.getAddress());
        result.put("information", feedback.getInformation());
        result.put("estimatedGrade", feedback.getEstimatedGrade());
        result.put("afDate", feedback.getAfDate());
        result.put("afTime", feedback.getAfTime());
        result.put("gmId", feedback.getGmId());
        result.put("assignDate", feedback.getAssignDate());
        result.put("assignTime", feedback.getAssignTime());
        result.put("state", feedback.getState());
        // Join supervisor
        Supervisor supervisor = supervisorService.getByTelId(feedback.getTelId());
        result.put("supervisor", supervisor != null ? supervisor : new Supervisor());
        // Join grid province
        GridProvince province = gridProvinceService.getById(feedback.getProvinceId());
        result.put("gridProvince", province != null ? province : new GridProvince());
        // Join grid city
        GridCity city = gridCityService.getById(feedback.getCityId());
        result.put("gridCity", city != null ? city : new GridCity());
        // Join grid member
        GridMember member = feedback.getGmId() != null && feedback.getGmId() > 0
                ? gridMemberService.getById(feedback.getGmId()) : null;
        result.put("gridMember", member != null ? member : new GridMember());
        // Join AQI based on estimated grade
        Aqi aqi = aqiService.getById(feedback.getEstimatedGrade());
        result.put("aqi", aqi != null ? aqi : new Aqi());

        return result;
    }

    /** Save new feedback */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody AqiFeedback aqiFeedback) {
        Map<String, Object> result = new HashMap<>();
        // Auto-set date/time
        if (aqiFeedback.getAfDate() == null) {
            aqiFeedback.setAfDate(java.time.LocalDate.now().toString());
        }
        if (aqiFeedback.getAfTime() == null) {
            aqiFeedback.setAfTime(java.time.LocalTime.now().toString().substring(0, 8));
        }
        aqiFeedback.setState(0); // default: unassigned
        boolean success = aqiFeedbackService.save(aqiFeedback);
        if (success) {
            result.put("code", 1); result.put("msg", "反馈提交成功"); result.put("data", aqiFeedback);
        } else {
            result.put("code", 0); result.put("msg", "反馈提交失败"); result.put("data", null);
        }
        return result;
    }

    /** Update feedback state (POST - for Grid compatibility) */
    @PostMapping("/updateAqiFeedbackState")
    public int updateState(@RequestBody Map<String, Object> body) {
        Integer afId = body.get("afId") != null ? Integer.valueOf(body.get("afId").toString()) : null;
        Integer state = body.get("state") != null ? Integer.valueOf(body.get("state").toString()) : null;
        if (afId == null || state == null) return 0;
        AqiFeedback feedback = aqiFeedbackService.getById(afId);
        if (feedback == null) return 0;
        feedback.setState(state);
        return aqiFeedbackService.updateById(feedback) ? 1 : 0;
    }

    /** Assign grid member to feedback (for Admin) */
    @PostMapping("/assign")
    public Map<String, Object> assign(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        Integer afId = body.get("afId") != null ? Integer.valueOf(body.get("afId").toString()) : null;
        Integer gmId = body.get("gmId") != null ? Integer.valueOf(body.get("gmId").toString()) : null;
        if (afId == null || gmId == null) {
            result.put("code", 0); result.put("msg", "参数不能为空"); result.put("data", null);
            return result;
        }
        AqiFeedback feedback = aqiFeedbackService.getById(afId);
        if (feedback == null) {
            result.put("code", 0); result.put("msg", "反馈工单不存在"); result.put("data", null);
            return result;
        }
        feedback.setGmId(gmId);
        feedback.setState(1); // assigned
        feedback.setAssignDate(java.time.LocalDate.now().toString());
        feedback.setAssignTime(java.time.LocalTime.now().toString().substring(0, 8));
        boolean success = aqiFeedbackService.updateById(feedback);
        if (success) {
            result.put("code", 1); result.put("msg", "指派成功"); result.put("data", null);
        } else {
            result.put("code", 0); result.put("msg", "指派失败"); result.put("data", null);
        }
        return result;
    }
}
