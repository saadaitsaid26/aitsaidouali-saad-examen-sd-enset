package ma.enset.banking.chatbot.dto;

public record ToolResponse(boolean success, String service, Object data, ApiError error) {
}
