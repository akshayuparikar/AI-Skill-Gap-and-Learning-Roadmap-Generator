package com.example.roadmap.web;

import com.example.roadmap.catalog.SkillCatalog;
import com.example.roadmap.dto.RoleView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles")
public class RoleController {

    private final SkillCatalog catalog;

    public RoleController(SkillCatalog catalog) {
        this.catalog = catalog;
    }

    @Operation(summary = "List supported target roles and the skills each one requires")
    @GetMapping
    public List<RoleView> roles() {
        return catalog.roleNames().stream()
                .map(name -> new RoleView(name, catalog.requirementsFor(name).orElseThrow()))
                .toList();
    }
}
