package com.example.hello;

import com.example.hello.function.HelloActivity;
import com.example.hello.service.GreetingService;
import com.microsoft.azure.functions.ExecutionContext;
import java.util.ArrayList;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloActivityTest {
    @Test
    void serializedNameProducesOnePlainTextGreeting() throws Exception {
        var messages = new ArrayList<String>();
        ExecutionContext execution = new ExecutionContext() {
            private final Logger logger = new Logger("test", null) {
                @Override public void info(String text) { messages.add(text); }
            };
            public Logger getLogger() { return logger; }
            public String getInvocationId() { return "test"; }
            public String getFunctionName() { return HelloActivity.NAME; }
        };

        var activity = new HelloActivity(new GreetingService());
        assertEquals("Hello World", activity.run("\"World\"", execution));
        assertEquals(java.util.List.of("Hello World"), messages);
    }
}
