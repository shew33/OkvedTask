package okved.model;

public record NormalizationResult(
        boolean success,
        String normalizedPhone,
        String error
) {
}