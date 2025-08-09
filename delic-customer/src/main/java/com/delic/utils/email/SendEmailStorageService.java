package com.delic.utils.email;


import com.delic.utils.CommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class SendEmailStorageService extends EmailStorageService {
    public SendEmailStorageService(EmailStorageConfig config) {
        this.config = config;
    }


    @Override
    public String getDefaultCaptcha() {
        return CommonUtils.generateRandomNumber();
    }

    @Override
    public String send(String phoneNumber, String message) {
        //local not handle
        return null;
    }

}
