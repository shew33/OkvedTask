package okved.service;

import okved.model.NormalizationResult;

public class PhoneNormalizer {

    public NormalizationResult normalize(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            return new NormalizationResult(false, null, "Входная строка пуста");
        }

        String digits = rawInput.replaceAll("\\D", "");

        if (digits.length() == 10 && digits.startsWith("9")) {
            digits = "7" + digits;
        } else if (digits.length() == 11 && digits.startsWith("8")) {
            digits = "7" + digits.substring(1);
        }

        if (digits.length() != 11) {
            return new NormalizationResult(false, null,
                    "номер должен содержать всего 11 цифр");
        }

        if (!digits.startsWith("7")) {
            return new NormalizationResult(false, null,
                    "номер после нормализации должен начинаться с 7");
        }

        if (digits.charAt(1) != '9') {
            return new NormalizationResult(false, null,
                    "номер должен соответствовать формату +79XXXXXXXXX");
        }

        return new NormalizationResult(true, "+" + digits, null);
    }
}