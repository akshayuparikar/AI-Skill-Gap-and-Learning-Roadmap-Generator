package com.example.roadmap.catalog;

/** How much a skill matters for a role. The weight drives the readiness score. */
public enum Importance {
    CORE(3), IMPORTANT(2), NICE_TO_HAVE(1);

    private final int weight;

    Importance(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
