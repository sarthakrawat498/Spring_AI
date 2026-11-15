package com.example.openai.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;

import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Masks common structured PII in retrieved text before it is sent to the model. */
public final class PIIMaskingDocumentProcessor implements DocumentPostProcessor {

    private static final Pattern EMAIL = Pattern.compile(
            "(?i)(?<![\\w.+-])[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}(?![\\w.-])");
    private static final Pattern US_SSN = Pattern.compile(
            "(?<!\\d)(?!000|666|9\\d\\d)\\d{3}[- ]?(?!00)\\d{2}[- ]?(?!0000)\\d{4}(?!\\d)");
    private static final Pattern CREDIT_CARD = Pattern.compile(
            "(?<!\\d)(?:\\d[ -]?){12,18}\\d(?!\\d)");
    private static final Pattern US_PHONE = Pattern.compile(
            "(?<!\\d)(?:\\+?1[ .-]?)?(?:\\(\\d{3}\\)|\\d{3})[ .-]?\\d{3}[ .-]?\\d{4}(?!\\d)");

    @Override
    public List<Document> process(Query query, List<Document> documents) {
        return documents.stream().map(document -> {
            String text = document.getText();
            if (!document.isText() || text == null) {
                return document;
            }

            text = replace(text, EMAIL, "[EMAIL]", value -> true);
            text = replace(text, US_SSN, "[SSN]", value -> true);
            text = replace(text, CREDIT_CARD, "[CREDIT_CARD]", PIIMaskingDocumentProcessor::passesLuhnCheck);
            text = replace(text, US_PHONE, "[PHONE]", value -> true);
            return document.mutate().text(text).build();
        }).toList();
    }

    private static String replace(String text, Pattern pattern, String replacement, Predicate<String> shouldMask) {
        Matcher matcher = pattern.matcher(text);
        StringBuffer masked = new StringBuffer();
        while (matcher.find()) {
            String match = matcher.group();
            matcher.appendReplacement(masked, Matcher.quoteReplacement(
                    shouldMask.test(match) ? replacement : match));
        }
        matcher.appendTail(masked);
        return masked.toString();
    }

    private static boolean passesLuhnCheck(String value) {
        String digits = value.replaceAll("\\D", "");
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return digits.length() >= 13 && digits.length() <= 19 && sum % 10 == 0;
    }
}
