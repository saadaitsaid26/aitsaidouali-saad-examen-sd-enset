package ma.enset.banking.chatbot.dto;

public record ChatResponse(String mode, String answer, String tool, Object result) {
}
