package com.cloudpos.merchant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@MapperScan({
    "com.cloudpos.framework.mapper",
    "com.cloudpos.merchant.mapper"
})
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.cloudpos")
public class CloudposMerchantApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudposMerchantApplication.class, args);
    }
}
