package com.example.cloudjob4serviceproductmanagement;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@MapperScan("com.example.cloudjob4serviceproductmanagement.product.mapper")
@EnableCaching
public class CloudJob4ServiceProductManagementApplication {

//    public static void main(String[] args) {
//        SpringApplication.run(CloudJob4ServiceProductManagementApplication.class, args);
//    }
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        // 创建MybatisPlusInterceptor的实例
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加⼀个内部拦截器PaginationInnerInterceptor，⽤于处理MyBatis的分⻚功 能
        // DbType.MYSQL指定了数据库类型为MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        // 返回配置好的MybatisPlusInterceptor实例
        return interceptor;
    }

    public static void main(String[] args) {
        for (int i = 0; i < 100; i++) {
            System.out.println(1);
            return;
        }
        System.out.println("end");
    }



}
