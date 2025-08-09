package com.delic.utils.email;


import com.delic.common.enums.EmailTypeEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;


@Data
@Component
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "platform.email")
public class EmailStorageConfig {

    private EmailTypeEnum type;

    private String defaultCaptcha;

}
