package com.neusoft.aqm.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("grid_member")
public class GridMember implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Integer gmId;
    private String gmName;
    private String gmCode;
    @JsonProperty("passWord")
    private String password;
    private Integer provinceId;
    private Integer cityId;
    private String tel;
    private Integer state;
    private String remarks;
}
