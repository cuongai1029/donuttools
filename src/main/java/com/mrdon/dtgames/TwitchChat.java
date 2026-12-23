package com.mrdon.dtgames;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Writer;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.SSLSocketFactory;

/** Read-only anonymous Twitch chat: "!join" or "!join MinecraftName". */
public final class TwitchChat {
    private static final Pattern LINE = Pattern.compile(
            "^:(\\w+)!\\S+ PRIVMSG #\\w+ :!join(?:\\s+([A-Za-z0-9_]{2,24}))?\\s*$", Pattern.CASE_INSENSITIVE);
    private static volatile Socket socket;

    private TwitchChat() {}

    public static void connect(String channel, Consumer<String> join, Consumer<String> status) {
        disconnect();
        String ch = channel.toLowerCase(java.util.Locale.ROOT);
        Thread thread = new Thread(() -> {
            try (Socket s = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697)) {
                socket = s;
                Writer out = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8);
                out.write("NICK justinfan48213\r\nJOIN #" + ch + "\r\n");
                out.flush();
                status.accept("Twitch connected: " + ch);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                for (String line; (line = in.readLine()) != null; ) {
                    if (line.startsWith("PING")) {
                        out.write("PONG :tmi.twitch.tv\r\n");
                        out.flush();
                    }
                    Matcher m = LINE.matcher(line);
                    if (m.find()) join.accept(m.group(2) != null ? m.group(2) : m.group(1));
                }
                status.accept("Twitch disconnected");
            } catch (Exception e) {
                status.accept("Twitch disconnected");
            }
        }, "dtg-twitch");
        thread.setDaemon(true);
        thread.start();
    }

    public static void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (Exception e) {
            // already closed
        }
    }
}
