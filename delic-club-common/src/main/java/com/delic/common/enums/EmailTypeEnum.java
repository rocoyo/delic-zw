package com.delic.common.enums;

import lombok.Getter;


@Getter
public enum EmailTypeEnum {

    LOCAL(0),

    SEND(1);


    private int value;

    EmailTypeEnum(int value) {
        this.value = value;
    }

}
