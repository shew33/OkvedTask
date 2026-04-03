package okved.service;

import okved.model.MatchResult;
import okved.model.OkvedEntry;

import java.util.Comparator;
import java.util.List;

public class OkvedMatcher {

    public MatchResult findBestMatch(String normalizedPhone, List<OkvedEntry> okvedEntries) {
        String phoneDigits = normalizedPhone.replaceAll("\\D", "");

        OkvedEntry best = null;
        int bestMatchLength = 0;

        for (OkvedEntry entry : okvedEntries) {
            int currentMatch = commonSuffixLength(phoneDigits, entry.digitsOnly());

            if (best == null || isBetter(entry, currentMatch, best, bestMatchLength)) {
                best = entry;
                bestMatchLength = currentMatch;
            }
        }

        if (best == null) {
            throw new IllegalStateException("Список ОКВЭД пуст");
        }

        if (bestMatchLength == 0) {
            OkvedEntry fallback = okvedEntries.stream()
                    .max(Comparator
                            .comparingInt((OkvedEntry e) -> e.digitsOnly().length())
                            .thenComparing(OkvedEntry::code))
                    .orElseThrow(() -> new IllegalStateException("Список ОКВЭД пуст"));

            return new MatchResult(fallback, 0, true);
        }

        return new MatchResult(best, bestMatchLength, false);
    }

    private boolean isBetter(OkvedEntry candidate, int candidateMatch,
                             OkvedEntry currentBest, int currentBestMatch) {
        if (candidateMatch != currentBestMatch) {
            return candidateMatch > currentBestMatch;
        }

        if (candidate.digitsOnly().length() != currentBest.digitsOnly().length()) {
            return candidate.digitsOnly().length() > currentBest.digitsOnly().length();
        }

        return candidate.code().compareTo(currentBest.code()) < 0;
    }

    private int commonSuffixLength(String left, String right) {
        int i = left.length() - 1;
        int j = right.length() - 1;
        int count = 0;

        while (i >= 0 && j >= 0 && left.charAt(i) == right.charAt(j)) {
            count++;
            i--;
            j--;
        }

        return count;
    }
}