package okved;

import okved.client.OkvedClient;
import okved.model.MatchResult;
import okved.model.NormalizationResult;
import okved.model.OkvedEntry;
import okved.service.OkvedFlattener;
import okved.service.OkvedMatcher;
import okved.service.PhoneNormalizer;

import java.util.List;

public class Main {

    private static final String OKVED_URL =
            "https://raw.githubusercontent.com/bergstar/testcase/refs/heads/master/okved.json";

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Использование: mvn exec:java -Dexec.args=\"<номер_телефона>\"");
            return;
        }

        String rawPhone = args[0];
        String okvedUrl = System.getenv().getOrDefault("OKVED_URL", OKVED_URL);

        PhoneNormalizer phoneNormalizer = new PhoneNormalizer();
        OkvedClient okvedClient = new OkvedClient();
        OkvedFlattener okvedFlattener = new OkvedFlattener();
        OkvedMatcher okvedMatcher = new OkvedMatcher();

        try {
            NormalizationResult normalizationResult = phoneNormalizer.normalize(rawPhone);

            if (!normalizationResult.success()) {
                System.out.println("false");
                System.out.println("Ошибка: " + normalizationResult.error());
                return;
            }

            List<OkvedEntry> flatOkvedList =
                    okvedFlattener.flatten(okvedClient.loadOkvedTree(okvedUrl));

            MatchResult matchResult =
                    okvedMatcher.findBestMatch(normalizationResult.normalizedPhone(), flatOkvedList);

            System.out.println("Исходный номер: " + rawPhone);
            System.out.println("Нормализованный номер: " + normalizationResult.normalizedPhone());
            System.out.println("Код ОКВЭД: " + matchResult.okved().code());
            System.out.println("Наименование ОКВЭД: " + matchResult.okved().name());
            System.out.println("Длина совпадения: " + matchResult.matchLength());
            System.out.println("Использована резервная стратегия: " + matchResult.fallbackUsed());

        } catch (Exception e) {
            System.out.println("false");
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}