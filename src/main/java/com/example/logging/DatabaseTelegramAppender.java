package com.example.logging;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.classic.Level;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Map;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

public class DatabaseTelegramAppender extends AppenderBase<ILoggingEvent> {

    // Setters used by logback config
    private String dbUrl;
    private String dbUser;
    private String dbPassword;
    private String telegramToken;
    private String telegramChatId;
    private String telegramLevel = "ERROR"; // default
    private int telegramLevelInt = Level.ERROR_INT;

    private HikariDataSource dataSource;
    private HttpClient httpClient;

    // setters for logback property binding
    public void setDbUrl(String dbUrl) { this.dbUrl = dbUrl; }
    public void setDbUser(String dbUser) { this.dbUser = dbUser; }
    public void setDbPassword(String dbPassword) { this.dbPassword = dbPassword; }
    public void setTelegramToken(String telegramToken) { this.telegramToken = telegramToken; }
    public void setTelegramChatId(String telegramChatId) { this.telegramChatId = telegramChatId; }
    public void setTelegramLevel(String level) {
        if (level != null) {
            this.telegramLevel = level;
            try {
                this.telegramLevelInt = Level.toLevel(level).toInt();
            } catch (Exception ex) {
                this.telegramLevelInt = Level.ERROR_INT;
            }
        }
    }

    @Override
    public void start() {
        try {
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(dbUrl);
            cfg.setUsername(dbUser);
            cfg.setPassword(dbPassword);
            // tune these if you want:
            cfg.setMaximumPoolSize(5);
            cfg.setMinimumIdle(1);
            dataSource = new HikariDataSource(cfg);

            httpClient = HttpClient.newHttpClient();

            super.start();
        } catch (Exception ex) {
            addError("Failed to start DatabaseTelegramAppender", ex);
        }
    }

    @Override
    public void stop() {
        if (dataSource != null) {
            dataSource.close();
        }
        super.stop();
    }

    @Override
    protected void append(ILoggingEvent event) {
        // Write to DB
        try (Connection conn = dataSource.getConnection()) {
            String sql = "INSERT INTO app_logs (timestamp, level, logger, thread, message, throwable, mdc) VALUES (?, ?, ?, ?, ?, ?, ?::jsonb)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTimestamp(1, new Timestamp(event.getTimeStamp()));
                ps.setString(2, event.getLevel().toString());
                ps.setString(3, event.getLoggerName());
                ps.setString(4, event.getThreadName());
                ps.setString(5, event.getFormattedMessage());

                IThrowableProxy tp = event.getThrowableProxy();
                String throwable = (tp != null) ? ThrowableProxyUtil.asString(tp) : null;
                ps.setString(6, throwable);

                Map<String,String> mdc = event.getMDCPropertyMap();
                String mdcJson = null;
                if (mdc != null && !mdc.isEmpty()) {
                    StringBuilder sb = new StringBuilder("{");
                    boolean first = true;
                    for (Map.Entry<String,String> e : mdc.entrySet()) {
                        if (!first) sb.append(",");
                        first = false;
                        sb.append("\"").append(escapeJson(e.getKey())).append("\":\"").append(escapeJson(e.getValue())).append("\"");
                    }
                    sb.append("}");
                    mdcJson = sb.toString();
                }
                ps.setString(7, mdcJson);

                ps.executeUpdate();
            }
        } catch (Exception ex) {
            // avoid infinite loops: use addError to log internal appender errors
            addError("Failed to write log to DB", ex);
        }

        // Send to Telegram if level is high enough
        try {
            if (event.getLevel().toInt() >= telegramLevelInt && telegramToken != null && telegramChatId != null) {
                String text = formatTelegramMessage(event);
                
                sendTelegramAsync(text);
            }
        } catch (Exception ex) {
            addError("Failed sending Telegram message", ex);
        }
    }

    private String formatTelegramMessage(ILoggingEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("Level: ").append(event.getLevel()).append("\n");
        sb.append("Logger: ").append(event.getLoggerName()).append("\n");
        sb.append("Thread: ").append(event.getThreadName()).append("\n");
        sb.append("Message: ").append(event.getFormattedMessage());
        // IThrowableProxy tp = event.getThrowableProxy();
        // if (tp != null) {
        //     sb.append("\nException:\n").append(ThrowableProxyUtil.asString(tp));
        // }
        
        return sb.toString();
    }

    private void sendTelegramAsync(String text) {
        try {
            // Print the text being sent so it's visible during development/runs
            System.out.println(text);
            addInfo("Telegram message: " + text);
            // String api = "https://api.telegram.org/bot" + telegramToken + "/sendMessage";
            String api = "https://api.telegram.org/bot"+telegramToken+"/sendMessage?chat_id="+URLEncoder.encode(telegramChatId, StandardCharsets.UTF_8)+"&text="+URLEncoder.encode(text, StandardCharsets.UTF_8)+"&parse_mode=Markdown";
            String payload = "";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(api))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            httpClient.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                      .exceptionally(ex -> {
                          addError("Telegram send failed", ex);
                          return null;
                      });
        } catch (Exception ex) {
            addError("Failed to prepare Telegram request", ex);
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
