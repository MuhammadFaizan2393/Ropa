package Utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoggingUtils {
    private final Logger logger = LogManager.getLogger(LoggingUtils.class);

    public void logInfo(String message) {
        logger.info(message);
    }

    public void logScenario(String scenarioName) {
        logger.info("Scenario: {}", scenarioName);
    }

    public void logStep(String stepDescription) {
        logger.info("Step: {}", stepDescription);
    }

    public void logError(String message) {
        logger.error(message);
    }
    public void logError(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
}
