package com.baidu.cloudsecurity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.util.CollectionUtils;

import java.util.*;

@SpringBootApplication
public class CloudSecurityApplication {

	public static void main(String[] args) {
		ArrayList<Object> objects = new ArrayList<>();
		Map<String, Object> o = JSON.parseObject("", new TypeReference<Map<String, Object>>() {
		});
		if (CollectionUtils.isEmpty(o)){
			o = new HashMap<>();
		}
		System.out.println(o.getOrDefault("xx", ""));
		SpringApplication.run(CloudSecurityApplication.class, args);
	}

}
