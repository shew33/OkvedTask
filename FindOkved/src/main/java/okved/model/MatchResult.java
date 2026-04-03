package okved.model;

public record MatchResult(
        OkvedEntry okved,
        int matchLength,
        boolean fallbackUsed
) {
}