package org.example.ai.tool;

import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class ToolRetryExecutor {

    public <T> T execute(Supplier<T> operation) {

        int maxAttempts = 3;

        for (int attempt = 1;
             attempt <= maxAttempts;
             attempt++) {

            try {

                return operation.get();

            } catch (TemporaryToolException ex) {

                if (attempt == maxAttempts) {
                    throw ex;
                }

                try {
                    Thread.sleep(200L * attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Retry interrupted",
                            interrupted);
                }
            }
        }

        throw new IllegalStateException(
                "Retry attempts exhausted");
    }
}