package com.atguigu.springcloud.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HellowController {

    public static final Logger logger = LoggerFactory.getLogger(HellowController.class);
    @RequestMapping(value = "/home/{home}",method = RequestMethod.GET)
    public String home(@PathVariable("home") String home){

        logger.info("start----");

        logger.info("end-----");
        return home;
    }
}
