package com.buildsmart.strategy;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Factory for managing expense processing strategies
 * Automatically discovers and maps strategies based on their category
 */
@Component
public class ExpenseStrategyFactory {
    private final Map<String, ExpenseProcessingStrategy> strategies;

    public ExpenseStrategyFactory(List<ExpenseProcessingStrategy> strategyList) {
        // Build a map of category -> strategy implementation
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(ExpenseProcessingStrategy::getCategory, strategy -> strategy));
    }

    /**
     * Get the appropriate strategy for the given expense category
     * @param category The expense category
     * @return The strategy implementation, or null if not found
     */
    public ExpenseProcessingStrategy getStrategy(String category) {
        return strategies.get(category);
    }

    /**
     * Get all available strategies
     * @return Map of all available strategies
     */
    public Map<String, ExpenseProcessingStrategy> getAvailableStrategies() {
        return strategies;
    }

    /**
     * Check if a strategy exists for the given category
     * @param category The expense category
     * @return true if strategy exists, false otherwise
     */
    public boolean hasStrategy(String category) {
        return strategies.containsKey(category);
    }
}
