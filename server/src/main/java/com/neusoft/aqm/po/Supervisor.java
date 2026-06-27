package com.neusoft.aqm.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("supervisor")
public class Supervisor implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId
    private String telId;
    @JsonProperty("passWord")
    private String password;
    private String realName;
    private String birthday;
    private Integer sex;
    private String remarks;
}
