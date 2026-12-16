package com.example.hello;

import com.example.hello.function.*;
import com.example.hello.service.GreetingService;
import com.microsoft.azure.functions.annotation.TimerTrigger;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.function.context.FunctionCatalog;

import java.util.Arrays;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class HelloTest {
    @Test
    void formatsGreeting() {
        assertEquals("Hello World", new GreetingService().apply("World"));
    }

    @Test
    void timerFiresAtSecondZeroEveryMinute() {
        var trigger = Arrays.stream(HelloTimer.class.getDeclaredMethods())
                .flatMap(method -> Arrays.stream(method.getParameters()))
                .filter(parameter -> parameter.isAnnotationPresent(TimerTrigger.class))
                .findFirst().orElseThrow().getAnnotation(TimerTrigger.class);
        assertEquals("0 * * * * *", trigger.schedule());
    }

    @Test
    void springWiresHandlersAndRegistersTheGreeting() {
        try (var context = SpringApplication.run(Application.class)) {
            assertNotNull(context.getBean(HelloTimer.class));
            assertNotNull(context.getBean(HelloOrchestrator.class));
            assertNotNull(context.getBean(HelloActivity.class));
            Function<String, String> greeting = context.getBean(FunctionCatalog.class)
                    .lookup("greetingService");
            assertEquals("Hello World", greeting.apply("World"));
        }
    }
}
