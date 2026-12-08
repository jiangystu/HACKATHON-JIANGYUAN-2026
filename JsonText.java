/** Encodes JSON strings and reads the text reply from a chat-completion response. */
public final class JsonText {
    private JsonText() {
    }

    public static String quote(String text) {
        StringBuilder quoted = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            switch (character) {
                case '"': quoted.append("\\\""); break;
                case '\\': quoted.append("\\\\"); break;
                case '\n': quoted.append("\\n"); break;
                case '\r': quoted.append("\\r"); break;
                case '\t': quoted.append("\\t"); break;
                default:
                    if (character < ' ') {
                        quoted.append(String.format("\\u%04x", (int) character));
                    } else {
                        quoted.append(character);
                    }
            }
        }
        return quoted.append('"').toString();
    }

    /** Reads choices[0].message.content, ignoring metadata and reasoning fields. */
    public static String readReply(String json) {
        int choices = findProperty(json, skipSpace(json, 0), "choices");
        requireCharacter(json, choices, '[');
        int firstChoice = skipSpace(json, choices + 1);
        int message = findProperty(json, firstChoice, "message");
        int content = findProperty(json, message, "content");
        return decodeString(json, content, stringEnd(json, content));
    }

    private static int findProperty(String json, int object, String name) {
        requireCharacter(json, object, '{');
        int key = skipSpace(json, object + 1);
        while (key < json.length() && json.charAt(key) != '}') {
            int end = stringEnd(json, key);
            int colon = skipSpace(json, end + 1);
            requireCharacter(json, colon, ':');
            int value = skipSpace(json, colon + 1);
            if (name.equals(decodeString(json, key, end))) {
                return value;
            }

            int separator = skipSpace(json, skipValue(json, value));
            if (separator < json.length() && json.charAt(separator) == '}') {
                break;
            }
            requireCharacter(json, separator, ',');
            key = skipSpace(json, separator + 1);
        }
        throw new IllegalArgumentException("Missing " + name);
    }

    /** Skips an unrelated value, respecting strings and nested objects or arrays. */
    private static int skipValue(String json, int start) {
        if (start >= json.length()) {
            throw new IllegalArgumentException("Missing JSON value");
        }

        char first = json.charAt(start);
        if (first == '"') {
            return stringEnd(json, start) + 1;
        }
        if (first == '[' || first == '{') {
            int depth = 1;
            for (int i = start + 1; i < json.length(); i++) {
                char character = json.charAt(i);
                if (character == '"') {
                    i = stringEnd(json, i);
                } else if (character == '[' || character == '{') {
                    depth++;
                } else if (character == ']' || character == '}') {
                    depth--;
                    if (depth == 0) {
                        return i + 1;
                    }
                }
            }
            throw new IllegalArgumentException("Unclosed JSON object or array");
        }

        int end = start;
        while (end < json.length() && ",}] \n\r\t".indexOf(json.charAt(end)) < 0) {
            end++;
        }
        return end;
    }

    private static int stringEnd(String json, int start) {
        requireCharacter(json, start, '"');
        for (int i = start + 1; i < json.length(); i++) {
            char character = json.charAt(i);
            if (character == '\\') {
                i++;
            } else if (character == '"') {
                return i;
            }
        }
        throw new IllegalArgumentException("Unclosed JSON string");
    }

    private static String decodeString(String json, int start, int end) {
        String encoded = json.substring(start + 1, end);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < encoded.length(); i++) {
            char character = encoded.charAt(i);
            if (character != '\\') {
                text.append(character);
                continue;
            }

            char escaped = encoded.charAt(++i);
            switch (escaped) {
                case '"': text.append('"'); break;
                case '\\': text.append('\\'); break;
                case '/': text.append('/'); break;
                case 'b': text.append('\b'); break;
                case 'f': text.append('\f'); break;
                case 'n': text.append('\n'); break;
                case 'r': text.append('\r'); break;
                case 't': text.append('\t'); break;
                case 'u':
                    if (i + 4 >= encoded.length()) {
                        throw new IllegalArgumentException("Incomplete Unicode escape");
                    }
                    text.append((char) Integer.parseInt(encoded.substring(i + 1, i + 5), 16));
                    i += 4;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown JSON escape");
            }
        }
        return text.toString();
    }

    private static int skipSpace(String json, int start) {
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        return start;
    }

    private static void requireCharacter(String json, int index, char expected) {
        if (index >= json.length() || json.charAt(index) != expected) {
            throw new IllegalArgumentException("Invalid JSON structure");
        }
    }
}
