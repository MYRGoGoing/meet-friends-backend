package com.example.usercenter.common;


import lombok.Data;

import java.io.Serializable;

/**
 * 通用分页请求参数
 *
 * @author
 */
@Data
public class DeleteRequest implements Serializable {

    private  static final  long serialVersionUID = 1L;

    private long id;

}
