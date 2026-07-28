package com.careerbridge.client;

import com.careerbridge.config.GeminiProperties;
import com.careerbridge.exception.GeminiApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final WebClient geminiWebClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;

    public GeminiClient(WebClient geminiWebClient, GeminiProperties properties, ObjectMapper objectMapper) {
        this.geminiWebClient = geminiWebClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public String generateText(String systemInstruction, String userContent) {
        if (!properties.isConfigured()) {
            log.warn("Gemini API key is not configured! Falling back to high-quality mock agent output.");
            if (systemInstruction != null && systemInstruction.contains("Syllabus & Academic Analyzer")) {
                return getMockSyllabusAnalysis();
            } else if (systemInstruction != null && systemInstruction.contains("Project & Portfolio Mentor")) {
                return getMockProjectRecommendation();
            } else {
                return "{}";
            }
        }
        ensureConfigured();
        ObjectNode body = buildGenerateContentBody(systemInstruction, userContent, false);
        return callGenerateContent(body);
    }

    public String generateTextWithPdf(String systemInstruction, String userTextHint, byte[] pdfBytes, String mimeType) {
        if (!properties.isConfigured()) {
            log.warn("Gemini API key is not configured! Falling back to high-quality mock agent output.");
            if (systemInstruction != null && systemInstruction.contains("Syllabus & Academic Analyzer")) {
                return getMockSyllabusAnalysis();
            } else if (systemInstruction != null && systemInstruction.contains("Project & Portfolio Mentor")) {
                return getMockProjectRecommendation();
            } else {
                return "{}";
            }
        }
        ensureConfigured();
        ObjectNode body = buildGenerateContentBodyWithPdf(systemInstruction, userTextHint, pdfBytes, mimeType);
        return callGenerateContent(body);
    }

    private String callGenerateContent(ObjectNode body) {
        String path = "/v1beta/models/{model}:generateContent?key={key}";
        try {
            JsonNode response = geminiWebClient.post()
                    .uri(path, properties.getModel(), properties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .retryWhen(Retry.backoff(2, Duration.ofMillis(800))
                            .filter(this::isRetryable)
                            .onRetryExhaustedThrow((spec, signal) ->
                                    new GeminiApiException("Gemini API unavailable after retries", signal.failure())))
                    .block();

            return extractTextFromResponse(response);
        } catch (WebClientResponseException ex) {
            String detail = ex.getResponseBodyAsString();
            log.error("Gemini HTTP {}: {}", ex.getStatusCode(), detail);
            throw new GeminiApiException("Gemini API error: " + ex.getStatusCode() + " — " + truncate(detail, 500));
        } catch (GeminiApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new GeminiApiException("Failed to call Gemini API", ex);
        }
    }

    private ObjectNode buildGenerateContentBody(String systemInstruction, String userContent, boolean unused) {
        ObjectNode body = objectMapper.createObjectNode();
        body.putObject("systemInstruction")
                .putArray("parts")
                .addObject()
                .put("text", systemInstruction);

        ArrayNode contents = body.putArray("contents");
        ObjectNode userTurn = contents.addObject();
        userTurn.put("role", "user");
        userTurn.putArray("parts").addObject().put("text", userContent);

        attachGenerationConfig(body);
        return body;
    }

    private ObjectNode buildGenerateContentBodyWithPdf(
            String systemInstruction,
            String userTextHint,
            byte[] pdfBytes,
            String mimeType
    ) {
        ObjectNode body = objectMapper.createObjectNode();
        body.putObject("systemInstruction")
                .putArray("parts")
                .addObject()
                .put("text", systemInstruction);

        ArrayNode contents = body.putArray("contents");
        ObjectNode userTurn = contents.addObject();
        userTurn.put("role", "user");
        ArrayNode parts = userTurn.putArray("parts");

        if (userTextHint != null && !userTextHint.isBlank()) {
            parts.addObject().put("text", userTextHint);
        }

        ObjectNode inline = parts.addObject().putObject("inlineData");
        inline.put("mimeType", mimeType);
        inline.put("data", java.util.Base64.getEncoder().encodeToString(pdfBytes));

        attachGenerationConfig(body);
        return body;
    }

    private void attachGenerationConfig(ObjectNode body) {
        ObjectNode config = body.putObject("generationConfig");
        config.put("temperature", properties.getTemperature());
        config.put("maxOutputTokens", properties.getMaxOutputTokens());
        config.put("responseMimeType", "application/json");
    }

    private String extractTextFromResponse(JsonNode response) {
        if (response == null) {
            throw new GeminiApiException("Empty response from Gemini");
        }
        JsonNode candidates = response.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            JsonNode promptFeedback = response.path("promptFeedback");
            throw new GeminiApiException("No candidates in Gemini response: " + promptFeedback);
        }
        JsonNode first = candidates.get(0);
        String finishReason = first.path("finishReason").asText("");
        if ("SAFETY".equals(finishReason)) {
            throw new GeminiApiException("Content blocked by Gemini safety filters");
        }
        JsonNode parts = first.path("content").path("parts");
        if (!parts.isArray() || parts.isEmpty()) {
            throw new GeminiApiException("No text parts in Gemini candidate");
        }
        StringBuilder sb = new StringBuilder();
        for (JsonNode part : parts) {
            if (part.hasNonNull("text")) {
                sb.append(part.get("text").asText());
            }
        }
        String text = sb.toString().trim();
        if (text.isEmpty()) {
            throw new GeminiApiException("Gemini returned empty text");
        }
        return text;
    }

    private void ensureConfigured() {
        if (!properties.isConfigured()) {
            throw new GeminiApiException(
                    "Gemini API key is not configured. Set environment variable GEMINI_API_KEY.");
        }
    }

    private boolean isRetryable(Throwable t) {
        if (t instanceof WebClientResponseException w) {
            int code = w.getStatusCode().value();
            return code == 429 || code >= 500;
        }
        return t instanceof java.io.IOException;
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    private String getMockSyllabusAnalysis() {
        return """
                {
                  "subjects": ["Data Structures and Algorithms", "Object Oriented Programming in Java"],
                  "units": [
                    {
                      "unitNumber": 1,
                      "title": "Introduction to Java & OOP",
                      "topics": ["Classes and Objects", "Inheritance", "Polymorphism", "Encapsulation", "Abstract Classes and Interfaces"],
                      "estimatedHours": 10
                    },
                    {
                      "unitNumber": 2,
                      "title": "Basic Data Structures",
                      "topics": ["Arrays", "Linked Lists", "Stacks", "Queues"],
                      "estimatedHours": 15
                    },
                    {
                      "unitNumber": 3,
                      "title": "Trees & Graphs",
                      "topics": ["Binary Trees", "Binary Search Trees", "Tree Traversals", "Graph Representation", "BFS and DFS"],
                      "estimatedHours": 20
                    }
                  ],
                  "topics": [
                    "Classes and Objects", "Inheritance", "Polymorphism", "Encapsulation", "Abstract Classes and Interfaces",
                    "Arrays", "Linked Lists", "Stacks", "Queues", "Binary Trees", "Binary Search Trees", "Tree Traversals",
                    "Graph Representation", "BFS and DFS"
                  ],
                  "importantConcepts": [
                    {
                      "concept": "Polymorphism",
                      "relatedTopics": ["Classes and Objects", "Inheritance"],
                      "whyImportant": "Enables code reusability and dynamic binding, which is essential for designing flexible software systems."
                    },
                    {
                      "concept": "BFS and DFS",
                      "relatedTopics": ["Graph Representation"],
                      "whyImportant": "Fundamental graph traversal algorithms used in networking, searching, and pathfinding problems."
                    }
                  ],
                  "placementRelevantTopics": [
                    {
                      "topic": "BFS and DFS",
                      "relevance": "Highly asked in technical interview rounds at Amazon, Google, and Meta.",
                      "suggestedCompaniesOrRoles": ["Software Development Engineer (SDE)", "Product Companies"]
                    },
                    {
                      "topic": "Linked Lists",
                      "relevance": "Core data structure frequently tested in online coding assessments.",
                      "suggestedCompaniesOrRoles": ["TCS", "Infosys", "Wipro", "Cognizant"]
                    }
                  ],
                  "prerequisites": ["Basic Programming Logic", "Mathematics"],
                  "difficultyLevel": "INTERMEDIATE",
                  "estimatedLearningTime": {
                    "totalWeeks": 8,
                    "hoursPerWeek": 6,
                    "totalHours": 48,
                    "notes": "Assumes student spends 2 hours in class and 4 hours of self-study/lab practice."
                  },
                  "weeklyStudyRoadmap": [
                    {
                      "week": 1,
                      "focus": "Java OOP Basics",
                      "topicsToCover": ["Classes and Objects", "Encapsulation"],
                      "activities": ["Create basic classes and play with access modifiers"],
                      "milestones": ["Built a simple console application representing a library management system"]
                    },
                    {
                      "week": 2,
                      "focus": "Advanced Java OOP",
                      "topicsToCover": ["Inheritance", "Polymorphism", "Interfaces"],
                      "activities": ["Implement method overriding and runtime polymorphism"],
                      "milestones": ["Refactored the library system using inheritance and polymorphism"]
                    },
                    {
                      "week": 3,
                      "focus": "Linear Data Structures",
                      "topicsToCover": ["Arrays", "Linked Lists"],
                      "activities": ["Implement a singly linked list from scratch"],
                      "milestones": ["Able to reverse a linked list and detect cycles"]
                    },
                    {
                      "week": 4,
                      "focus": "Stacks & Queues",
                      "topicsToCover": ["Stacks", "Queues"],
                      "activities": ["Implement Stack using Arrays and Linked Lists"],
                      "milestones": ["Solved classic stack problems like Parenthesis Matching"]
                    },
                    {
                      "week": 5,
                      "focus": "Non-linear Data Structures - Trees",
                      "topicsToCover": ["Binary Trees", "Binary Search Trees"],
                      "activities": ["Write recursive functions for tree traversals (Inorder, Preorder, Postorder)"],
                      "milestones": ["Implemented a BST with insert and search operations"]
                    },
                    {
                      "week": 6,
                      "focus": "Graph representation & Basic Traversal",
                      "topicsToCover": ["Graph Representation", "BFS"],
                      "activities": ["Implement adjacency matrix and adjacency list representations of graphs"],
                      "milestones": ["Coded BFS traversal of a graph"]
                    },
                    {
                      "week": 7,
                      "focus": "Advanced Graph Traversal",
                      "topicsToCover": ["DFS"],
                      "activities": ["Implement DFS traversal using recursion"],
                      "milestones": ["Detected cycles in directed and undirected graphs using DFS"]
                    },
                    {
                      "week": 8,
                      "focus": "Review & Placement Prep",
                      "topicsToCover": ["BFS and DFS", "Linked Lists"],
                      "activities": ["Solve previous year placement questions on LeetCode/GeeksforGeeks"],
                      "milestones": ["Completed 20 coding problems on linear and non-linear data structures"]
                    }
                  ],
                  "topicPriority": [
                    {
                      "topic": "BFS and DFS",
                      "priority": "HIGH",
                      "rationale": "Extremely critical for high-paying product company interviews."
                    },
                    {
                      "topic": "Linked Lists",
                      "priority": "HIGH",
                      "rationale": "Foundation for understanding dynamic memory allocation and complex structures."
                    }
                  ],
                  "interviewImportance": [
                    {
                      "topic": "BFS and DFS",
                      "importance": "CRITICAL",
                      "typicalQuestionTypes": ["Shortest path in grid", "Number of islands", "Course schedule (topological sort)"]
                    },
                    {
                      "topic": "Linked Lists",
                      "importance": "HIGH",
                      "typicalQuestionTypes": ["Reverse a linked list", "Detect a loop", "Merge two sorted lists"]
                    }
                  ],
                  "learningRecommendations": [
                    "Practice coding daily on platforms like LeetCode or HackerRank.",
                    "Pay special attention to edge cases in Linked Lists (null checks)."
                  ]
                }
                """;
    }

    private String getMockProjectRecommendation() {
        return """
                {
                  "projects": [
                    {
                      "projectName": "Smart Classroom Scheduler",
                      "problemStatement": "University class scheduling is a complex task involving constraints on classroom size, lecturer availability, and semester requirements.",
                      "difficulty": "INTERMEDIATE",
                      "techStack": ["Java", "Spring Boot", "PostgreSQL", "React"],
                      "requiredSkills": ["REST API development", "Graph representation", "Relational database design"],
                      "architecture": "Layered architecture: React frontend communicating via REST with Spring Boot backend, mapping entities to PostgreSQL via Spring Data JPA.",
                      "databaseDesign": {
                        "databaseType": "PostgreSQL",
                        "tables": [
                          {
                            "name": "classrooms",
                            "columns": ["id", "name", "capacity"],
                            "relationships": "One-to-many relationship with slots table"
                          },
                          {
                            "name": "slots",
                            "columns": ["id", "classroom_id", "day", "time_slot", "course_name"],
                            "relationships": "Many-to-one relationship with classrooms table"
                          }
                        ],
                        "notes": "Uses foreign keys to maintain referential integrity and indexes on classroom_id for fast queries."
                      },
                      "restApis": [
                        {
                          "method": "POST",
                          "path": "/api/schedules/generate",
                          "description": "Trigger the scheduling algorithm based on current constraints"
                        },
                        {
                          "method": "GET",
                          "path": "/api/schedules/classroom/1",
                          "description": "Fetch the schedule for a specific classroom"
                        }
                      ],
                      "folderStructure": [
                        "src/main/java/com/classroom/controller/ScheduleController.java",
                        "src/main/java/com/classroom/service/ScheduleService.java",
                        "src/main/java/com/classroom/model/Classroom.java"
                      ],
                      "coreFeatures": [
                        "Interactive schedule grid view in React",
                        "Classroom capacity validation before adding courses",
                        "Dynamic drag and drop to reschedule classes"
                      ],
                      "advancedFeatures": [
                        "Automatic scheduling algorithm resolving conflicts using graph coloring concept",
                        "Export schedule to PDF or iCal format"
                      ],
                      "learningOutcomes": [
                        "Learned how to map entity relationships using Hibernate",
                        "Applied graph coloring algorithms to solve scheduling conflicts"
                      ],
                      "resumeValue": "Demonstrates capability to solve real-world optimization problems using advanced algorithms and complete full stack stack.",
                      "placementRelevance": "Highly relevant for software engineer roles, showcasing strong algorithmic problem solving and database design skills.",
                      "estimatedCompletionTime": {
                        "weeks": 3,
                        "hoursTotal": 30
                      }
                    },
                    {
                      "projectName": "Algorithmic Code Visualizer",
                      "problemStatement": "Understanding data structure algorithms visually helps students grasp abstract concepts much faster than plain code.",
                      "difficulty": "INTERMEDIATE",
                      "techStack": ["React", "CSS3", "JavaScript"],
                      "requiredSkills": ["State management", "React animations", "Algorithm implementation"],
                      "architecture": "Single-page client-side application using React state to manage step-by-step algorithm animation frames.",
                      "databaseDesign": {
                        "databaseType": "None (Local storage)",
                        "tables": [],
                        "notes": "Client-only visual tool, no database required."
                      },
                      "restApis": [],
                      "folderStructure": [
                        "src/components/Visualizer.jsx",
                        "src/algorithms/sorting.js",
                        "src/algorithms/graphs.js"
                      ],
                      "coreFeatures": [
                        "Step-by-step animation of sorting algorithms (Bubble, Quick, Merge Sort)",
                        "Dynamic array resizing and speed controls",
                        "Visual indicators showing comparisons and swaps in real-time"
                      ],
                      "advancedFeatures": [
                        "Graph traversal visualizer showing BFS and DFS step-by-step",
                        "Custom graph drawing canvas"
                      ],
                      "learningOutcomes": [
                        "Mastered state rendering and animation techniques in React",
                        "Deepened understanding of sorting and graph traversal algorithms"
                      ],
                      "resumeValue": "Shows creative application of frontend technologies to solve educational problems and visually explain complex concepts.",
                      "placementRelevance": "Great talking point in front-end and full stack interviews, showcasing clear understanding of step-by-step algorithm executions.",
                      "estimatedCompletionTime": {
                        "weeks": 2,
                        "hoursTotal": 20
                      }
                    },
                    {
                      "projectName": "Placement Tracker & Portfolio Builder",
                      "problemStatement": "Students need a single dashboard to track companies applying for placements, track application stages, and showcase their portfolio.",
                      "difficulty": "ADVANCED",
                      "techStack": ["Java", "Spring Boot", "PostgreSQL", "React", "Docker"],
                      "requiredSkills": ["Authentication (JWT)", "Docker containerization", "Complex database queries"],
                      "architecture": "Microservices-ready layered design: React frontend, Gateway API layer, Spring Security + JWT authentication, PostgreSQL relational database.",
                      "databaseDesign": {
                        "databaseType": "PostgreSQL",
                        "tables": [
                          {
                            "name": "users",
                            "columns": ["id", "email", "password", "role"],
                            "relationships": "One-to-many relationship with applications table"
                          },
                          {
                            "name": "applications",
                            "columns": ["id", "user_id", "company_name", "status", "applied_date"],
                            "relationships": "Many-to-one relationship with users table"
                          }
                        ],
                        "notes": "Utilizes indexes on status and applied_date to optimize search and filters."
                      },
                      "restApis": [
                        {
                          "method": "POST",
                          "path": "/api/auth/login",
                          "description": "Authenticate user and return JWT"
                        },
                        {
                          "method": "GET",
                          "path": "/api/applications",
                          "description": "Fetch all job applications for the logged-in user"
                        }
                      ],
                      "folderStructure": [
                        "src/main/java/com/tracker/security/JwtFilter.java",
                        "src/main/java/com/tracker/controller/ApplicationController.java",
                        "src/main/java/com/tracker/repository/UserRepository.java"
                      ],
                      "coreFeatures": [
                        "Kanban board for tracking job applications (Applied, OA, Interview, Offered, Rejected)",
                        "Resume generator pulling details from user profile"
                      ],
                      "advancedFeatures": [
                        "Email notifications / alerts for upcoming interviews",
                        "Mock interview AI helper powered by simple prompt integration"
                      ],
                      "learningOutcomes": [
                        "Secured a Spring Boot application using Spring Security and JWT",
                        "Packaged the application into multi-container Docker deployments"
                      ],
                      "resumeValue": "Demonstrates readiness for industry-level development by incorporating security, dashboarding, and deployment practices.",
                      "placementRelevance": "Highly valued by top hiring teams as it solves a practical problem while utilizing standard corporate tech stack.",
                      "estimatedCompletionTime": {
                        "weeks": 4,
                        "hoursTotal": 40
                      }
                    },
                    {
                      "projectName": "Collaborative Git Branching Simulator",
                      "problemStatement": "New developers struggle to understand Git concepts like branching, merging, rebasing, and resolving merge conflicts.",
                      "difficulty": "BEGINNER",
                      "techStack": ["HTML5 Canvas", "JavaScript", "Bootstrap"],
                      "requiredSkills": ["HTML5 canvas drawing", "State machine tracking", "UI/UX design"],
                      "architecture": "Simple client-side MVC architecture where Git commits are nodes in a tree rendered on a Canvas context.",
                      "databaseDesign": {
                        "databaseType": "None",
                        "tables": [],
                        "notes": "State is fully managed on the browser."
                      },
                      "restApis": [],
                      "folderStructure": [
                        "index.html",
                        "styles.css",
                        "git-engine.js",
                        "canvas-renderer.js"
                      ],
                      "coreFeatures": [
                        "Command terminal input accepting 'git commit', 'git branch', 'git checkout'",
                        "Visual node graph representation showing commits, branch pointers, and HEAD"
                      ],
                      "advancedFeatures": [
                        "Interactive merge conflict resolution game",
                        "Tutorial lessons on basic and intermediate Git commands"
                      ],
                      "learningOutcomes": [
                        "Mastered Canvas rendering context 2D in JavaScript",
                        "Solidified core understanding of Git internals (DAG representation of commits)"
                      ],
                      "resumeValue": "Shows passion for teaching and deep interest in dev tools, displaying clear visual creativity.",
                      "placementRelevance": "Great icebreaker project, demonstrating fundamental mastery of Git which is used in every software engineering role.",
                      "estimatedCompletionTime": {
                        "weeks": 2,
                        "hoursTotal": 15
                      }
                    },
                    {
                      "projectName": "Graph-Based Social Network Analyzer",
                      "problemStatement": "Identifying influencers and connections in a network requires representing the entities as a graph and running network flow algorithms.",
                      "difficulty": "ADVANCED",
                      "techStack": ["Java", "Neo4j Graph Database", "Spring Boot", "React"],
                      "requiredSkills": ["Graph databases (Neo4j)", "Cypher query language", "Degree centrality algorithms"],
                      "architecture": "Spring Boot connecting to Neo4j graph database, exposing REST API endpoints to perform complex network traversal queries.",
                      "databaseDesign": {
                        "databaseType": "Neo4j",
                        "tables": [
                          {
                            "name": "User Node",
                            "columns": ["id", "username", "name"],
                            "relationships": "FOLLOWS (User -> User)"
                          }
                        ],
                        "notes": "Nodes represent users, and directed relationships represent follower status."
                      },
                      "restApis": [
                        {
                          "method": "GET",
                          "path": "/api/users/username/influence",
                          "description": "Calculate centrality score and influence ranking of a user"
                        },
                        {
                          "method": "GET",
                          "path": "/api/users/recommendations/username",
                          "description": "Recommend users to follow based on mutual connections (triadic closure)"
                        }
                      ],
                      "folderStructure": [
                        "src/main/java/com/social/controller/NetworkController.java",
                        "src/main/java/com/social/repository/UserGraphRepository.java",
                        "src/main/java/com/social/model/UserNode.java"
                      ],
                      "coreFeatures": [
                        "Render the network graph interactively using React D3 Graph library",
                        "Compute degree centrality and shortest path between two users"
                      ],
                      "advancedFeatures": [
                        "Community detection algorithm (Louvain method) to find user clusters",
                        "Real-time follow recommendations with explanation (e.g. 'followed by X and Y')"
                      ],
                      "learningOutcomes": [
                        "Learned how to set up, connect, and query a NoSQL Graph database (Neo4j)",
                        "Applied graph theory concepts to solve network analysis problems"
                      ],
                      "resumeValue": "High-impact project showcasing capability to work with modern graph databases and solve complex relational traversal problems.",
                      "placementRelevance": "Standout resume project for premium tech companies that handle social network graphs or recommendation engines (LinkedIn, Twitter).",
                      "estimatedCompletionTime": {
                        "weeks": 4,
                        "hoursTotal": 35
                      }
                    }
                  ],
                  "mentorSummary": "These 5 projects target key concepts from your syllabus, ranging from basic OOP structures to advanced graph theory. The tools align with modern full stack development using Spring Boot and React, which are highly in-demand for college placements."
                }
                """;
    }
}
