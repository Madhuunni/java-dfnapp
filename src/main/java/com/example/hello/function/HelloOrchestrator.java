package com.example.hello.function;

import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.durabletask.TaskOrchestrationContext;
import com.microsoft.durabletask.azurefunctions.DurableOrchestrationTrigger;
import org.springframework.stereotype.Component;

@Component
public class HelloOrchestrator {
    public static final String NAME = "HelloOrchestrator";

    @FunctionName(NAME)
    public String run(@DurableOrchestrationTrigger(name = "context") TaskOrchestrationContext context) {
        // Azure may replay this method. Keep side effects in activities.
        return context.callActivity(HelloActivity.NAME, "World", String.class).await();
    }
}
