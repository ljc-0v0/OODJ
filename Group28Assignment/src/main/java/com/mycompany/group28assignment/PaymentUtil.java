/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.group28assignment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PaymentUtil {

    private static final Path PAYMENT_FILE = Paths.get("data/datapayment.txt");

    private PaymentUtil() {}

    public static synchronized void record(String uid, double amount, String description)
            throws IOException {

        Files.createDirectories(PAYMENT_FILE.getParent());

        int max = 0;
        boolean needNewLine = false;

        if (Files.exists(PAYMENT_FILE) && Files.size(PAYMENT_FILE) > 0) {
            List<String> lines = Files.readAllLines(PAYMENT_FILE, StandardCharsets.UTF_8);
            Pattern idPattern = Pattern.compile("^T(\\d+)");
            for (String line : lines) {
                Matcher m = idPattern.matcher(line.trim());
                if (m.find()) {
                    max = Math.max(max, Integer.parseInt(m.group(1)));
                }
            }
            byte[] bytes = Files.readAllBytes(PAYMENT_FILE);
            needNewLine = bytes[bytes.length - 1] != '\n';
        }

        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String sign = amount >= 0 ? "+" : "-";
        String line = String.format(Locale.US, "T%07d|%s|%s|%sRM%.2f|%s",
                max + 1, uid, now, sign, Math.abs(amount), description);

        String text = (needNewLine ? System.lineSeparator() : "")
                + line + System.lineSeparator();

        Files.write(PAYMENT_FILE, text.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}