package kdg.be.com.integration4.util;

public class FormatUtils {

    public static String formatEnum(Enum<?> value) {
        if (value == null) return "";

        String[] words = value.name().toLowerCase().split("_");

        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) continue;

            result.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }

        return result.toString().trim();
    }
}