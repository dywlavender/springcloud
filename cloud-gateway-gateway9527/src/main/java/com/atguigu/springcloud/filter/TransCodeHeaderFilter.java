package com.atguigu.springcloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class TransCodeHeaderFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1、向header中放入transCode信息
//        ServerHttpRequest build = exchange.getRequest().mutate().header("transCode", TransCodeBodyFilter.transCode).build();
//        //2、将现在的build变成change对象 exchange.mutate().request(build).build()
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -5;
    }
}
