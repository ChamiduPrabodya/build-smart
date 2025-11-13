package com.buildsmart.controller;

import com.buildsmart.strategy.ExpenseStrategyFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Demo controller to showcase the Strategy Pattern implementation
 * This controller demonstrates how different expense categories are handled
 */
@RestController
@RequestMapping("/api/strategy-demo")
@CrossOrigin(origins = "*")
public class StrategyDemoController {

    private final ExpenseStrategyFactory strategyFactory;

    public StrategyDemoController(ExpenseStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    /**
     * Get all available expense processing strategies
     * @return Map of strategies and their categories
     */
    @GetMapping("/strategies")
    public Map<String, String> getAvailableStrategies() {
        Map<String, String> strategyInfo = new HashMap<>();
        
        strategyFactory.getAvailableStrategies().forEach((category, strategy) -> {
            strategyInfo.put(category, "Processing strategy for " + category + " expenses");
        });
        
        return strategyInfo;
    }

    /**
     * Get information about the Strategy Pattern implementation
     * @return Information about the pattern
     */
    @GetMapping("/info")
    public Map<String, Object> getStrategyPatternInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("pattern", "Strategy Pattern");
        info.put("description", "Different expense categories are processed using specific strategies");
        info.put("benefits", new String[]{
            "Category-specific processing logic",
            "Flexible expense handling",
            "Easy to add new expense categories",
            "Separation of concerns"
        });
        info.put("implementedStrategies", strategyFactory.getAvailableStrategies().keySet());
        info.put("totalStrategies", strategyFactory.getAvailableStrategies().size());
        
        return info;
    }
}
