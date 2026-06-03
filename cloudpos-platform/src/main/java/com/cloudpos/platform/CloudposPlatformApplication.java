package com.cloudpos.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan({
    "com.cloudpos.framework.mapper",
    "com.cloudpos.platform.mapper"
})
@SpringBootApplication(scanBasePackages = "com.cloudpos")
public class CloudposPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudposPlatformApplication.class, args);
    }
}
