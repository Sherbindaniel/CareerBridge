# CareerBridge AI - Backend Setup Guide

Hello Backend Developer! To get Agents 5 and 6 fully functional with Gemini 2.5 Flash, please follow these strict steps on your machine.

## 1. Project Initialization
1. Go to [Spring Initializr](https://start.spring.io/).
2. Set configuration: **Maven**, **Java 21**, **Spring Boot 3.3.x**.
3. Add dependencies: **Spring Web**, **Lombok**.
4. Generate, download, and extract the project.

## 2. Update `pom.xml` for Spring AI
Add the Spring AI BOM and the Google Gemini starter to your `pom.xml`:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.0.0-M1</version> <!-- Check latest milestone/release -->
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- ... your other dependencies ... -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-google-genai-spring-boot-starter</artifactId>
    </dependency>
</dependencies>

<repositories>
    <repository>
        <id>spring-milestones</id>
        <name>Spring Milestones</name>
        <url>https://repo.spring.io/milestone</url>
        <snapshots><enabled>false</enabled></snapshots>
    </repository>
</repositories>
```

## 3. Configure `application.properties`
Add your Gemini API Key.
```properties
spring.application.name=careerbridge-backend
server.port=8080

# Spring AI Gemini Configuration
spring.ai.google.genai.api-key=YOUR_GEMINI_API_KEY
```

## 4. Test Controller Implementation
Create `AgentController.java` to test the connection.

```java
package com.careerbridge.backend.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AgentController {

    private final ChatClient chatClient;

    public AgentController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/test")
    public String testGemini() {
        return chatClient.prompt()
                .user("Tell me a quick joke about Java developers.")
                .call()
                .content();
    }
}
```

Run your Spring Boot application and navigate to `http://localhost:8080/api/test` in your browser. If you get a joke back, your AI setup is successful and ready for Agents 5 and 6 integrations!
