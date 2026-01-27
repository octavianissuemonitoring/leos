package eu.europa.ec.leos.domain.ai;

import lombok.Getter;

@Getter
public enum AICategories {
    DESCRIPTION_GENERATION("digital_public_service", "llm_description_generation"),
    DATA_GENERATION("data", "llm_data_generation"),
    DIGITAL_SOLUTIONS("digital_solution", "llm_solutions_generation"),
    INTEROPERABILITY_ASSESSMENT("digital_public_service", "llm_interoperability_generation"),
    DATA_FLOW_ANALYSIS("data_flow", "llm_data_flows_generation");
    private final String categoryName;
    private final String techniqueName;

    AICategories(String categoryName, String techniqueName) {
        this.categoryName = categoryName;
        this.techniqueName = techniqueName;
    }

    public static AICategories getCategory(final String techniqueName) {
        for (final AICategories category : AICategories.values()) {
            if (category.getTechniqueName().equals(techniqueName)) {
                return category;
            }
        }
        return null;
    }
}
