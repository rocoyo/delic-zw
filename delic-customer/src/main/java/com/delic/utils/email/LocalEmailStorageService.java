package com.delic.utils.email;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class LocalEmailStorageService extends EmailStorageService {
    public LocalEmailStorageService(EmailStorageConfig config) {
        this.config = config;
    }


    @Override
    public String getDefaultCaptcha() {
        return null == config.getDefaultCaptcha() ? "dc1234" : config.getDefaultCaptcha();
    }

    @Override
    public String send(String phoneNumber, String message) {
        //local not handle
        return null;
    }

}
