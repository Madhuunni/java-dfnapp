package com.example.hello.function;

import com.example.hello.service.GreetingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.durabletask.azurefunctions.DurableActivityTrigger;
import org.springframework.stereotype.Component;

@Component
public class HelloActivity {
    public static final String NAME = "HelloActivity";
    private final GreetingService greetings;
    private final ObjectMapper json = new ObjectMapper();

    public HelloActivity(GreetingService greetings) {
        this.greetings = greetings;
    }

    @FunctionName(NAME)
    public String run(@DurableActivityTrigger(name = "recipient") String recipient,
                      ExecutionContext execution) throws JsonProcessingException {
        // The Durable activity binding supplies the serialized JSON payload.
        String message = greetings.apply(json.readValue(recipient, String.class));
        execution.getLogger().info(message);
        return message;
    }
}
