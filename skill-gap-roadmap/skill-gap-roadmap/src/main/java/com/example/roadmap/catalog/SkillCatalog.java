package com.example.roadmap.catalog;

import static com.example.roadmap.catalog.Importance.CORE;
import static com.example.roadmap.catalog.Importance.IMPORTANT;
import static com.example.roadmap.catalog.Importance.NICE_TO_HAVE;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * In-memory knowledge base of target IT roles and the skills they need.
 * Kept in code so the project runs with zero setup; move it to the database
 * or a JSON file if you want recruiters/admins to edit it.
 */
@Component
public class SkillCatalog {

    private final Map<String, SkillInfo> skills = new LinkedHashMap<>();
    private final Map<String, List<RoleRequirement>> roles = new LinkedHashMap<>();

    public SkillCatalog() {
        registerSkills();
        registerRoles();
    }

    public List<String> roleNames() {
        return new ArrayList<>(roles.keySet());
    }

    /** Returns the catalog's spelling of a role name, ignoring case and surrounding spaces. */
    public Optional<String> canonicalRole(String role) {
        return roles.keySet().stream().filter(k -> k.equalsIgnoreCase(role.trim())).findFirst();
    }

    public Optional<List<RoleRequirement>> requirementsFor(String role) {
        return roles.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(role.trim()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    /** Info for a skill; unknown skills get a sensible generic entry. */
    public SkillInfo infoFor(String skill) {
        SkillInfo info = skills.get(skill);
        if (info != null) {
            return info;
        }
        return new SkillInfo(skill, 12,
                List.of("Fundamentals of " + skill, "Hands-on practice", "Build a small demo"),
                List.of("Official " + skill + " documentation", "A beginner course on YouTube or freeCodeCamp"));
    }

    private void skill(String name, int hours, List<String> topics, List<String> resources) {
        skills.put(name, new SkillInfo(name, hours, topics, resources));
    }

    private void registerSkills() {
        skill("Java", 40,
                List.of("Syntax, OOP, collections", "Generics and exceptions", "Streams and lambdas", "Multithreading basics"),
                List.of("Java Programming (MOOC.fi)", "Oracle Java Tutorials", "Effective Java (book)"));
        skill("Data Structures & Algorithms", 60,
                List.of("Arrays, strings, hashing", "Linked lists, stacks, queues", "Trees and graphs", "Sorting, searching, recursion", "Dynamic programming basics"),
                List.of("NeetCode 150 roadmap", "LeetCode Easy/Medium", "Striver's SDE sheet"));
        skill("SQL", 25,
                List.of("SELECT, WHERE, ORDER BY", "Joins and aggregations", "Subqueries and window functions", "Indexes and normalization"),
                List.of("SQLBolt", "Mode SQL Tutorial", "LeetCode Database problems"));
        skill("Spring Boot", 40,
                List.of("Dependency injection and beans", "REST controllers and validation", "Spring Data JPA", "Exception handling and profiles", "Testing with JUnit and MockMvc"),
                List.of("Spring Boot reference documentation", "spring.io guides", "Baeldung Spring Boot series"));
        skill("Hibernate/JPA", 20,
                List.of("Entities and relationships", "Lazy vs eager loading", "Transactions", "N+1 problem and fetch joins"),
                List.of("Baeldung JPA tutorials", "Vlad Mihalcea's blog"));
        skill("REST APIs", 15,
                List.of("HTTP methods and status codes", "Resource design and versioning", "Pagination and error format", "OpenAPI/Swagger docs"),
                List.of("restfulapi.net", "Postman Learning Center"));
        skill("Git", 8,
                List.of("Commits, branches, merges", "Pull requests and code review", "Resolving conflicts"),
                List.of("Pro Git (free book)", "Learn Git Branching (interactive)"));
        skill("JUnit/Mockito", 15,
                List.of("Unit test structure", "Mocking dependencies", "Integration tests", "Test coverage with JaCoCo"),
                List.of("Baeldung JUnit 5 guide", "Mockito documentation"));
        skill("Spring Security", 20,
                List.of("Authentication vs authorization", "JWT tokens", "Role-based access", "Password hashing"),
                List.of("Spring Security reference", "Baeldung Spring Security series"));
        skill("Docker", 15,
                List.of("Images and containers", "Dockerfile best practices", "docker-compose", "Containerizing a Spring Boot app"),
                List.of("Docker official getting started", "TechWorld with Nana Docker course"));
        skill("Microservices", 30,
                List.of("Service decomposition", "API gateway and service discovery", "Inter-service communication", "Resilience patterns"),
                List.of("microservices.io patterns", "Spring Cloud documentation"));
        skill("Kafka/RabbitMQ", 20,
                List.of("Producers and consumers", "Topics, queues, partitions", "Retries and dead-letter queues"),
                List.of("Confluent Kafka 101", "RabbitMQ tutorials"));
        skill("Linux", 15,
                List.of("File system and permissions", "Shell commands and pipes", "Processes and services", "Bash scripting basics"),
                List.of("Linux Journey", "OverTheWire Bandit"));
        skill("CI/CD", 15,
                List.of("Pipelines and stages", "GitHub Actions workflows", "Automated build and test", "Deploy on merge"),
                List.of("GitHub Actions documentation", "Jenkins user handbook"));
        skill("AWS", 30,
                List.of("EC2, S3, IAM", "RDS and networking basics", "Deploying a Spring Boot app", "Cost awareness"),
                List.of("AWS Cloud Practitioner prep", "AWS Skill Builder free tier"));
        skill("Kubernetes", 30,
                List.of("Pods, deployments, services", "ConfigMaps and secrets", "Scaling and rolling updates"),
                List.of("Kubernetes official tutorials", "KodeKloud CKAD basics"));
        skill("HTML/CSS", 20,
                List.of("Semantic HTML", "Flexbox and grid", "Responsive design"),
                List.of("MDN Web Docs", "freeCodeCamp Responsive Web Design"));
        skill("JavaScript", 35,
                List.of("Types, functions, closures", "DOM and events", "Promises and async/await", "ES6+ features"),
                List.of("javascript.info", "MDN JavaScript Guide"));
        skill("React", 35,
                List.of("Components and props", "State and hooks", "Routing and forms", "Calling REST APIs"),
                List.of("react.dev learn", "Scrimba React course"));
        skill("Python", 35,
                List.of("Syntax and data types", "Functions and modules", "File handling", "Virtual environments and pip"),
                List.of("Python official tutorial", "Automate the Boring Stuff"));
        skill("Pandas/NumPy", 25,
                List.of("DataFrames and Series", "Cleaning and reshaping data", "GroupBy and merges", "Vectorized operations"),
                List.of("Pandas user guide", "Kaggle Pandas micro-course"));
        skill("Excel", 15,
                List.of("Formulas and lookups", "Pivot tables", "Charts"),
                List.of("ExcelJet tutorials", "Microsoft Excel training"));
        skill("Data Visualization", 20,
                List.of("Choosing the right chart", "Power BI or Tableau dashboards", "Storytelling with data"),
                List.of("Power BI Guided Learning", "Storytelling with Data (book)"));
        skill("Statistics", 25,
                List.of("Descriptive statistics", "Probability basics", "Hypothesis testing", "Correlation vs causation"),
                List.of("Khan Academy Statistics", "StatQuest on YouTube"));
        skill("Selenium", 25,
                List.of("Locators and waits", "Page Object Model", "TestNG or JUnit integration", "Cross-browser runs"),
                List.of("Selenium documentation", "Test Automation University"));
        skill("Manual Testing", 20,
                List.of("Test case design", "Bug lifecycle", "Regression and smoke testing"),
                List.of("ISTQB Foundation syllabus", "Ministry of Testing"));
        skill("Postman/API Testing", 12,
                List.of("Collections and environments", "Assertions and test scripts", "Newman in CI"),
                List.of("Postman Learning Center", "REST Assured guide"));
        skill("System Design Basics", 25,
                List.of("Scalability and caching", "Load balancing", "Database choices", "Designing a URL shortener"),
                List.of("System Design Primer (GitHub)", "ByteByteGo"));
        skill("Terraform", 20,
                List.of("Providers and resources", "State management", "Modules"),
                List.of("HashiCorp Learn Terraform"));
    }

    private void registerRoles() {
        roles.put("Java Backend Developer", List.of(
                new RoleRequirement("Java", CORE),
                new RoleRequirement("Spring Boot", CORE),
                new RoleRequirement("SQL", CORE),
                new RoleRequirement("REST APIs", CORE),
                new RoleRequirement("Data Structures & Algorithms", CORE),
                new RoleRequirement("Hibernate/JPA", IMPORTANT),
                new RoleRequirement("Git", IMPORTANT),
                new RoleRequirement("JUnit/Mockito", IMPORTANT),
                new RoleRequirement("Spring Security", IMPORTANT),
                new RoleRequirement("Docker", IMPORTANT),
                new RoleRequirement("Microservices", NICE_TO_HAVE),
                new RoleRequirement("Kafka/RabbitMQ", NICE_TO_HAVE),
                new RoleRequirement("AWS", NICE_TO_HAVE),
                new RoleRequirement("CI/CD", NICE_TO_HAVE)));

        roles.put("Full Stack Java Developer", List.of(
                new RoleRequirement("Java", CORE),
                new RoleRequirement("Spring Boot", CORE),
                new RoleRequirement("SQL", CORE),
                new RoleRequirement("JavaScript", CORE),
                new RoleRequirement("React", CORE),
                new RoleRequirement("HTML/CSS", CORE),
                new RoleRequirement("REST APIs", IMPORTANT),
                new RoleRequirement("Hibernate/JPA", IMPORTANT),
                new RoleRequirement("Git", IMPORTANT),
                new RoleRequirement("Data Structures & Algorithms", IMPORTANT),
                new RoleRequirement("Docker", NICE_TO_HAVE),
                new RoleRequirement("Spring Security", NICE_TO_HAVE),
                new RoleRequirement("JUnit/Mockito", NICE_TO_HAVE)));

        roles.put("DevOps Engineer", List.of(
                new RoleRequirement("Linux", CORE),
                new RoleRequirement("Git", CORE),
                new RoleRequirement("Docker", CORE),
                new RoleRequirement("CI/CD", CORE),
                new RoleRequirement("AWS", IMPORTANT),
                new RoleRequirement("Kubernetes", IMPORTANT),
                new RoleRequirement("Python", IMPORTANT),
                new RoleRequirement("Terraform", NICE_TO_HAVE),
                new RoleRequirement("SQL", NICE_TO_HAVE)));

        roles.put("Data Analyst", List.of(
                new RoleRequirement("SQL", CORE),
                new RoleRequirement("Excel", CORE),
                new RoleRequirement("Python", CORE),
                new RoleRequirement("Pandas/NumPy", IMPORTANT),
                new RoleRequirement("Data Visualization", IMPORTANT),
                new RoleRequirement("Statistics", IMPORTANT),
                new RoleRequirement("Git", NICE_TO_HAVE)));

        roles.put("QA Automation Engineer", List.of(
                new RoleRequirement("Java", CORE),
                new RoleRequirement("Selenium", CORE),
                new RoleRequirement("Manual Testing", CORE),
                new RoleRequirement("SQL", IMPORTANT),
                new RoleRequirement("Postman/API Testing", IMPORTANT),
                new RoleRequirement("Git", IMPORTANT),
                new RoleRequirement("CI/CD", NICE_TO_HAVE),
                new RoleRequirement("JUnit/Mockito", NICE_TO_HAVE)));
    }
}
