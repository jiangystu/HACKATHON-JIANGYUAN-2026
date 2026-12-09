import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/** Sends AI review requests and records each successful explanation before returning it. */
public class AIHelper {
    private final Path configFile;
    private final Path logFile;

    public AIHelper(Path configFile, Path logFile) {
        this.configFile = configFile;
        this.logFile = logFile;
    }

    public String ask(String prompt) throws AIServiceException {
        Config config = readConfig();
        String reply = requestReply(config, prompt);
        try {
            String entry = "[" + LocalDateTime.now().withNano(0) + "]\n" + reply + "\n\n";
            Files.writeString(logFile, entry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new AIServiceException("Could not write data/ai_log.txt.");
        }
        return reply;
    }

    private Config readConfig() throws AIServiceException {
        Config config = new Config();
        try (BufferedReader reader = Files.newBufferedReader(configFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#")) {
                    continue;
                }
                int equals = line.indexOf('=');
                if (equals > 0) {
                    config.set(line.substring(0, equals).trim(), line.substring(equals + 1).trim());
                }
            }
        } catch (NoSuchFileException e) {
            throw new AIServiceException("Set up config.txt to enable online review.");
        } catch (IOException e) {
            throw new AIServiceException("Could not read config.txt.");
        }

        if (config.key.isBlank() || config.key.equals("PASTE_YOUR_API_KEY_HERE") || config.model.isBlank()) {
            throw new AIServiceException("Add an API key and model to config.txt.");
        }
        return config;
    }

    private String requestReply(Config config, String prompt) throws AIServiceException {
        HttpURLConnection connection = null;
        try {
            URL endpoint = URI.create(config.endpoint).toURL();
            if (!"https".equals(endpoint.getProtocol())) {
                throw new AIServiceException("The AI endpoint must use HTTPS.");
            }

            connection = (HttpURLConnection) endpoint.openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(5000);
            boolean useGpt62Sol = config.model.equals("gpt-6.2-sol");
            connection.setReadTimeout(useGpt62Sol ? 45000 : 20000);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + config.key);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);

            String tokenSettings = ",\"max_tokens\":1000";
            if (useGpt62Sol) {
                tokenSettings = ",\"max_completion_tokens\":1000,\"reasoning_effort\":\"low\"";
            }

            String body = "{\"model\":" + JsonText.quote(config.model)
                    + ",\"stream\":false" + tokenSettings
                    + ",\"messages\":[{\"role\":\"user\",\"content\":"
                    + JsonText.quote(prompt) + "}]}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }

            int status = connection.getResponseCode();
            if (status != 200) {
                throw new AIServiceException("AI service returned HTTP " + status + ".");
            }

            try (InputStream response = connection.getInputStream()) {
                byte[] replyBytes = response.readNBytes(256 * 1024 + 1);
                if (replyBytes.length > 256 * 1024) {
                    throw new AIServiceException("The AI reply was too large.");
                }
                String reply = JsonText.readReply(new String(replyBytes, StandardCharsets.UTF_8)).trim();
                if (reply.isEmpty()) {
                    throw new AIServiceException("The AI service returned an empty explanation.");
                }
                return reply;
            }
        } catch (IOException e) {
            throw new AIServiceException("Could not reach the AI service. Check your connection.");
        } catch (IllegalArgumentException e) {
            throw new AIServiceException("Check the AI endpoint or try again if the reply was invalid.");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** Keeps the file settings together while preparing a request. */
    private static class Config {
        private String key = "";
        private String endpoint = "https://api.ilmu.ai/v1/chat/completions";
        private String model = "ilmu-nemo-nano";

        private void set(String name, String value) {
            switch (name) {
                case "key": key = value; break;
                case "endpoint": endpoint = value; break;
                case "model": model = value; break;
                default: break;
            }
        }
    }
}
