package com.atguigu.springcloud.filter;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.factory.rewrite.CachedBodyOutputMessage;
import org.springframework.cloud.gateway.support.BodyInserterContext;
import org.springframework.cloud.gateway.support.DefaultServerRequest;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserter;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Component
public class TransCodeBodyFilter implements GlobalFilter, Ordered {
    public static  String transCode = "before";


    private ThreadLocal<String> transCodeThreadLocal = new ThreadLocal<>();
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String methodValue = request.getMethodValue();
        //1、判断是否是post请求
        if (HttpMethod.POST.name().equalsIgnoreCase(methodValue)){
            DefaultServerRequest serverRequest = new DefaultServerRequest(exchange);
            List<String> strings = new ArrayList<>();
            // 2、获取body内容
            Mono<String> modifyBody = serverRequest.bodyToMono(String.class).flatMap(body -> {
                HashMap<String, String> map = JSONObject.parseObject(body, new TypeReference<HashMap<String, String>>() {
                });
                // 2.1 将body的transCode放在常量字段中
                transCodeThreadLocal.set(map.getOrDefault("transCode","default"));
                return Mono.just(body);
            });
            // 3、重新构造body
            BodyInserter bodyInserter = BodyInserters.fromPublisher(modifyBody, String.class);
            //4、重新构造header
            HttpHeaders newHeader = new HttpHeaders();
            newHeader.putAll(exchange.getRequest().getHeaders());
            newHeader.remove(HttpHeaders.CONTENT_LENGTH);
            CachedBodyOutputMessage outputMessage = new CachedBodyOutputMessage(exchange, newHeader);
            //5、重新构造exchange对象
            return bodyInserter.insert(outputMessage,new BodyInserterContext()).then(Mono.defer(()->{
                ServerHttpRequestDecorator decorator = new ServerHttpRequestDecorator(exchange.getRequest()){
                    @Override
                    public HttpHeaders getHeaders(){
                        long contentLength = newHeader.getContentLength();
                        HttpHeaders httpHeaders = new HttpHeaders();
                        httpHeaders.putAll(super.getHeaders());
                        if (contentLength>0){
                            httpHeaders.setContentLength(contentLength);
                        }else {
                            httpHeaders.set(HttpHeaders.TRANSFER_ENCODING, "chunked");
                        }
                        return httpHeaders;
                    }

                    @Override
                    public Flux<DataBuffer> getBody(){
                        return outputMessage.getBody();
                    }
                };
                ServerWebExchange decoratorBuild = exchange.mutate().request(decorator).build();
                //                1 向headers中放入信息
                ServerHttpRequest serverHttpRequest = decoratorBuild.getRequest().mutate().header("transCode", transCodeThreadLocal.get()).build();
//                 2 将现在的serverHttpRequest变成change对象
                ServerWebExchange webExchange = exchange.mutate().request(serverHttpRequest).build();
                return chain.filter(webExchange);            }));
        }

        return chain.filter(exchange);
    }

    // order需要小与 headerAddFilter
    @Override
    public int getOrder() {
        return -10;
    }
}
