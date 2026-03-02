package com.baidu.cloudsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Configuration

public class UserDetailsConfig {

    @Bean
    public InMemoryUserDetailsManager inMemoryConfiguration(){
        InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
        manager.createUser(User.withDefaultPasswordEncoder().username("test").password("123").build());
        return manager;
    }

    public static void main(String[] args) {
        System.out.println(new BigDecimal("0.800").multiply(new BigDecimal("100")).setScale(0, RoundingMode.FLOOR).toPlainString());
    }
}
