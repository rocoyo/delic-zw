package com.delic.utils.email;


import com.delic.common.enums.EmailTypeEnum;
import com.delic.common.utils.spring.SpringUtils;
import lombok.Getter;

import java.util.Objects;


public final class EmailStorageFactory {

    private static EmailStorageConfig config;

    @Getter
    private static EmailStorageService emailStorageService;

    static {
        config = SpringUtils.getBean(EmailStorageConfig.class);
        emailStorageService = build();
    }


    private static synchronized EmailStorageService build() {
        if (!Objects.isNull(emailStorageService)) {
            return emailStorageService;
        }
        if (config.getType() == EmailTypeEnum.LOCAL) {
            return new LocalEmailStorageService(config);
        }
        return new LocalEmailStorageService(config);
    }

}
