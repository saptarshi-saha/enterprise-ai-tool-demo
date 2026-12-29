package org.example.ai.tool;

public record ToolResult<T>(
        boolean success,
        T data,
        ToolError error
) {

    public static <T> ToolResult<T> success(T data) {
        return new ToolResult<>(true, data, null);
    }

    public static <T> ToolResult<T> failure(
            String code,
            String message,
            boolean retryable) {

        return new ToolResult<>(
                false,
                null,
                new ToolError(code, message, retryable)
        );
    }
}