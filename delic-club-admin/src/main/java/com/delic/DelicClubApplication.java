package com.delic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 *
 * @author club
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class DelicClubApplication {
    public static void main(String[] args) {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(DelicClubApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  DelicClub启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}