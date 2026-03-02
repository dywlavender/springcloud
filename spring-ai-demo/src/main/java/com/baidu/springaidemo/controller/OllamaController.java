package com.baidu.springaidemo.controller;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class OllamaController {

    @Autowired
    private OllamaChatModel ollamaChatModel;

    @GetMapping(value = "/ollama/ai/chat",produces = "text/html")
    public Flux<String> ollamaChat(String prompt) {

        String call = ollamaChatModel.call(prompt);
        Flux<String> stream = ollamaChatModel.stream(prompt);
        return stream;
//        return call;call
    }
}
