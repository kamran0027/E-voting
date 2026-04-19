package com.eci.evoting.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class IdGenerator {

    private static final SecureRandom random = new SecureRandom();
    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String DIGITS = "0123456789";

    public static String generateVoterId() {
        // Format: VTR-STATE-XXXXXXXX (e.g. VTR-JH-AB3F7C2D)
        String stateCode = "JH";
        StringBuilder sb = new StringBuilder("VTR-").append(stateCode).append("-");
        for (int i = 0; i < 8; i++) {
            sb.append(ALPHANUM.charAt(random.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static String generateUserId(String prefix) {
        // Format: VTR-2024-XXXXX
        String year = String.valueOf(LocalDateTime.now().getYear());
        StringBuilder sb = new StringBuilder(prefix).append("-").append(year).append("-");
        for (int i = 0; i < 5; i++) {
            sb.append(ALPHANUM.charAt(random.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static String generateTokenNumber() {
        // Format: TKN-YYYYMMDD-XXXXXXXXXX
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        StringBuilder sb = new StringBuilder("TKN-").append(date).append("-");
        for (int i = 0; i < 10; i++) {
            sb.append(ALPHANUM.charAt(random.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static String generateTempPassword() {
        // 10-char alphanumeric password
        StringBuilder sb = new StringBuilder();
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789@#!";
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String generateNominationSerial(Long electionId, Long constituencyId) {
        return String.format("NOM-%03d-%03d-%04d", electionId, constituencyId, random.nextInt(9000) + 1000);
    }

    public static String generateAdminId() {
        return "ECI-" + String.format("%04d", random.nextInt(9000) + 1000);
    }
}
