package com.delic.web.domain;

import lombok.Data;

import java.io.Serializable;


@Data
public class BasePage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer pageSize;

    private Integer pageNum;
}
