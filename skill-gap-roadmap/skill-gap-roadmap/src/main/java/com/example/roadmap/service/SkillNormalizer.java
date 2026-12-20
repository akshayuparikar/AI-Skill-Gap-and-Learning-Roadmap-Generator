package com.example.roadmap.service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Maps the many ways people type a skill ("springboot", "Spring-Boot", "js") to one canonical name
 * so that the gap comparison is reliable.
 */
@Component
public class SkillNormalizer {

    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("java", "Java"),
            Map.entry("core java", "Java"),
            Map.entry("java8", "Java"),
            Map.entry("java17", "Java"),
            Map.entry("java21", "Java"),
            Map.entry("spring", "Spring Boot"),
            Map.entry("springboot", "Spring Boot"),
            Map.entry("spring boot", "Spring Boot"),
            Map.entry("spring framework", "Spring Boot"),
            Map.entry("sql", "SQL"),
            Map.entry("mysql", "SQL"),
            Map.entry("postgres", "SQL"),
            Map.entry("postgresql", "SQL"),
            Map.entry("oracle sql", "SQL"),
            Map.entry("dsa", "Data Structures & Algorithms"),
            Map.entry("data structures", "Data Structures & Algorithms"),
            Map.entry("algorithms", "Data Structures & Algorithms"),
            Map.entry("data structures and algorithms", "Data Structures & Algorithms"),
            Map.entry("data structures & algorithms", "Data Structures & Algorithms"),
            Map.entry("hibernate", "Hibernate/JPA"),
            Map.entry("jpa", "Hibernate/JPA"),
            Map.entry("spring data jpa", "Hibernate/JPA"),
            Map.entry("hibernate/jpa", "Hibernate/JPA"),
            Map.entry("rest", "REST APIs"),
            Map.entry("rest api", "REST APIs"),
            Map.entry("rest apis", "REST APIs"),
            Map.entry("restful", "REST APIs"),
            Map.entry("restful apis", "REST APIs"),
            Map.entry("git", "Git"),
            Map.entry("github", "Git"),
            Map.entry("gitlab", "Git"),
            Map.entry("junit", "JUnit/Mockito"),
            Map.entry("mockito", "JUnit/Mockito"),
            Map.entry("junit5", "JUnit/Mockito"),
            Map.entry("junit/mockito", "JUnit/Mockito"),
            Map.entry("unit testing", "JUnit/Mockito"),
            Map.entry("spring security", "Spring Security"),
            Map.entry("jwt", "Spring Security"),
            Map.entry("docker", "Docker"),
            Map.entry("containers", "Docker"),
            Map.entry("microservices", "Microservices"),
            Map.entry("microservice", "Microservices"),
            Map.entry("spring cloud", "Microservices"),
            Map.entry("kafka", "Kafka/RabbitMQ"),
            Map.entry("rabbitmq", "Kafka/RabbitMQ"),
            Map.entry("kafka/rabbitmq", "Kafka/RabbitMQ"),
            Map.entry("linux", "Linux"),
            Map.entry("bash", "Linux"),
            Map.entry("shell scripting", "Linux"),
            Map.entry("ci/cd", "CI/CD"),
            Map.entry("cicd", "CI/CD"),
            Map.entry("jenkins", "CI/CD"),
            Map.entry("github actions", "CI/CD"),
            Map.entry("aws", "AWS"),
            Map.entry("amazon web services", "AWS"),
            Map.entry("kubernetes", "Kubernetes"),
            Map.entry("k8s", "Kubernetes"),
            Map.entry("html", "HTML/CSS"),
            Map.entry("css", "HTML/CSS"),
            Map.entry("html/css", "HTML/CSS"),
            Map.entry("html5", "HTML/CSS"),
            Map.entry("javascript", "JavaScript"),
            Map.entry("js", "JavaScript"),
            Map.entry("es6", "JavaScript"),
            Map.entry("react", "React"),
            Map.entry("reactjs", "React"),
            Map.entry("react.js", "React"),
            Map.entry("python", "Python"),
            Map.entry("pandas", "Pandas/NumPy"),
            Map.entry("numpy", "Pandas/NumPy"),
            Map.entry("pandas/numpy", "Pandas/NumPy"),
            Map.entry("excel", "Excel"),
            Map.entry("ms excel", "Excel"),
            Map.entry("power bi", "Data Visualization"),
            Map.entry("tableau", "Data Visualization"),
            Map.entry("data visualization", "Data Visualization"),
            Map.entry("statistics", "Statistics"),
            Map.entry("selenium", "Selenium"),
            Map.entry("testng", "Selenium"),
            Map.entry("manual testing", "Manual Testing"),
            Map.entry("postman", "Postman/API Testing"),
            Map.entry("api testing", "Postman/API Testing"),
            Map.entry("postman/api testing", "Postman/API Testing"),
            Map.entry("system design", "System Design Basics"),
            Map.entry("system design basics", "System Design Basics"),
            Map.entry("terraform", "Terraform"));

    public String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.trim().replaceAll("\\s+", " ");
        String key = cleaned.toLowerCase(Locale.ROOT);
        String canonical = ALIASES.get(key);
        if (canonical != null) {
            return canonical;
        }
        // "Spring-Boot" / "spring_boot" -> "spring boot"
        String relaxed = key.replace('-', ' ').replace('_', ' ');
        canonical = ALIASES.get(relaxed);
        return canonical != null ? canonical : cleaned;
    }

    public Set<String> normalizeAll(Collection<String> raw) {
        Set<String> result = new LinkedHashSet<>();
        for (String s : raw) {
            String n = normalize(s);
            if (!n.isBlank()) {
                result.add(n);
            }
        }
        return result;
    }
}
