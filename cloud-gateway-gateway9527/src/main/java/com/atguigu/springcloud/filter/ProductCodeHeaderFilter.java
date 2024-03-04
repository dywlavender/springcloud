package com.atguigu.springcloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class ProductCodeHeaderFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//                1 向headers中放入信息
//        ServerHttpRequest serverHttpRequest = exchange.getRequest().mutate().header("productCode", ProductCodeBodyFilter.productCode).build();
////                 2 将现在的serverHttpRequest变成change对象
//        ServerWebExchange webExchange = exchange.mutate().request(serverHttpRequest).build();

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -9;
    }
}
