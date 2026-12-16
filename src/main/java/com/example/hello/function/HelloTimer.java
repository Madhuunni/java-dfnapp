package com.example.hello.function;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.TimerTrigger;
import com.microsoft.durabletask.azurefunctions.DurableClientContext;
import com.microsoft.durabletask.azurefunctions.DurableClientInput;
import org.springframework.stereotype.Component;

@Component
public class HelloTimer {
    @FunctionName("HelloTimer")
    public void run(
            @TimerTrigger(name = "timer", schedule = "0 * * * * *") String timer,
            @DurableClientInput(name = "client") DurableClientContext client,
            ExecutionContext execution) {
        String id = client.getClient().scheduleNewOrchestrationInstance(HelloOrchestrator.NAME);
        execution.getLogger().info("Started greeting orchestration " + id);
    }
}
