# Hello World every minute

This Java 21 project uses Azure Durable Functions and Spring Cloud Function. The output appears in the Functions host logs. The app starts on a schedule and has no HTTP endpoints.

## Run on Windows with PowerShell

Install a Java 21 JDK, Maven 3.9.9, Azure Functions Core Tools v4 and Azurite. The first build and host startup need internet access for dependencies and the Azure Functions extension bundle. With Node.js installed, you can install Azurite using `npm install -g azurite`.

Open two terminals in the directory containing pom.xml. Start the local storage emulator in the first terminal. Leave its blob, queue and table services running.

```powershell
azurite --silent --location .azurite --skipApiVersionCheck
```

In the second terminal, check that Maven uses Java 21. Copy the example settings once, then build and launch the packaged app.

```powershell
mvn -version
func --version
Copy-Item local.settings.example.json local.settings.json
mvn clean package
Set-Location target/azure-functions/hello-local
func start
```

Look for HelloTimer, HelloOrchestrator and HelloActivity at startup. At the next minute boundary the timer starts a workflow. Allow extra time for the Java worker and storage queues on the first run. The activity writes `Hello World` and returns it as the workflow output. Stop the host and Azurite with Ctrl+C. Run `mvn test` from the project root to check the schedule, Spring wiring and greeting without running Azurite.

## Follow one invocation

| File | Role |
| --- | --- |
| function/HelloTimer.java | Every minute, start a new durable orchestration and log its instance ID. |
| function/HelloOrchestrator.java | Schedule HelloActivity with the input World and await its result. |
| function/HelloActivity.java | Call the Spring bean and log the message outside replayable orchestration code. |
| service/GreetingService.java | Implement the Spring Cloud Function bean greetingService as a Java Function. |
| host.json | Load the extension bundle and use the task hub HelloMinuteHub. |

Java paths are relative to src/main/java/com/example/hello. The six fields in `0 * * * * *` start with seconds. To run every five minutes, change the annotation to `0 */5 * * * *`, update the schedule test and rebuild.

The timer schedules work at second zero. The time at which the activity logs depends on queue and worker availability. Independent workflows may overlap and an activity can be delivered more than once. Keep future side effects idempotent.

## Azure configuration

Use a Functions v4 app with Java 21, FUNCTIONS_WORKER_RUNTIME set to java, MAIN_CLASS set to com.example.hello.Application and a working AzureWebJobsStorage configuration supporting Blob, Queue and Table storage. UseDevelopmentStorage=true is for Azurite on your computer. Give each independent app sharing a storage account its own durable task hub name. Use the Function App log stream or Application Insights traces to view the greeting.

Each scheduled invocation creates durable history. For a long-running deployment, plan for storage costs and periodic cleanup of completed instances. Disable the timer by setting AzureWebJobs.HelloTimer.Disabled to true in the app settings when finished.

[Durable Functions Java quickstart](https://learn.microsoft.com/en-us/azure/durable-task/durable-functions/quickstart-java) · [Timer trigger](https://learn.microsoft.com/en-us/azure/azure-functions/functions-bindings-timer)
