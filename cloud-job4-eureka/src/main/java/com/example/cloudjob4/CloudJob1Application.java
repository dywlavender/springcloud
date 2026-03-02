package com.example.cloudjob4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class CloudJob1Application {

    public static void main(String[] args) {
        SpringApplication.run(CloudJob1Application.class, args);
    }

}
