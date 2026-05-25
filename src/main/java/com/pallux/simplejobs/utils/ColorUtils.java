package com.pallux.simplejobs.utils;

import net.md_5.bungee.api.ChatColor;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern GRADIENT_PATTERN = Pattern.compile("<gradient:(#[A-Fa-f0-9]{6}):(#[A-Fa-f0-9]{6})>([^<]+)</gradient>");

    /**
     * Colorizes a string with hex colors and gradients
     */
    public static String colorize(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }

        // Process gradients first
        message = processGradients(message);

        // Process hex colors
        message = processHexColors(message);

        // Process legacy color codes
        message = ChatColor.translateAlternateColorCodes('&', message);

        return message;
    }

    /**
     * Colorizes a list of strings
     */
    public static List<String> colorize(List<String> messages) {
        List<String> colorized = new ArrayList<>();
        for (String message : messages) {
            colorized.add(colorize(message));
        }
        return colorized;
    }

    /**
     * Process hex color codes in format &#RRGGBB
     */
    private static String processHexColors(String message) {
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            String hexCode = matcher.group(1);
            matcher.appendReplacement(buffer, ChatColor.of("#" + hexCode).toString());
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

    /**
     * Process gradient colors in format <gradient:#RRGGBB:#RRGGBB>text</gradient>
     */
    private static String processGradients(String message) {
        Matcher matcher = GRADIENT_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            String startHex = matcher.group(1);
            String endHex = matcher.group(2);
            String text = matcher.group(3);

            String gradient = applyGradient(text, startHex, endHex);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(gradient));
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

    /**
     * Apply gradient to text
     */
    private static String applyGradient(String text, String startHex, String endHex) {
        Color startColor = Color.decode(startHex);
        Color endColor = Color.decode(endHex);

        StringBuilder result = new StringBuilder();
        int length = text.length();

        for (int i = 0; i < length; i++) {
            char c = text.charAt(i);

            if (c == ' ') {
                result.append(c);
                continue;
            }

            float ratio = (float) i / (float) (length - 1);

            int red = (int) (startColor.getRed() + ratio * (endColor.getRed() - startColor.getRed()));
            int green = (int) (startColor.getGreen() + ratio * (endColor.getGreen() - startColor.getGreen()));
            int blue = (int) (startColor.getBlue() + ratio * (endColor.getBlue() - startColor.getBlue()));

            Color color = new Color(red, green, blue);
            result.append(ChatColor.of(color)).append(c);
        }

        return result.toString();
    }

    /**
     * Strip all color codes from a string
     */
    public static String stripColor(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        return ChatColor.stripColor(colorize(message));
    }
}