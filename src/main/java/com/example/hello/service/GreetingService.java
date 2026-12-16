package com.example.hello.service;

import java.util.function.Function;
import org.springframework.stereotype.Service;

@Service
public class GreetingService implements Function<String, String> {
    @Override
    public String apply(String recipient) {
        return "Hello " + recipient;
    }
}
