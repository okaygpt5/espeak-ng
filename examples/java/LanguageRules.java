package examples.java;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/**
 * Loads simple language-to-voice mappings from a JSON file.
 */
public class LanguageRules {
    private final Map<String, JSONObject> rules = new HashMap<>();

    public LanguageRules(Path path) throws IOException {
        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        JSONObject obj = new JSONObject(content);
        for (String key : obj.keySet()) {
            rules.put(key, obj.getJSONObject(key));
        }
    }

    /**
     * Returns the default voice for the given language code, or the code itself if not found.
     */
    public String voiceFor(String lang) {
        JSONObject rule = rules.get(lang);
        if (rule != null) {
            return rule.optString("voice", lang);
        }
        return lang;
    }

    /**
     * @return the set of language codes defined in the rules file.
     */
    public String[] languages() {
        return rules.keySet().toArray(new String[0]);
    }
}
