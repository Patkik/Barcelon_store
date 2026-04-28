package com.example.barcelonastore.util;

import java.util.Locale;

/**
 * Utility class to generate QR Ph compliant strings (EMVCo standard)
 */
public class QRPhGenerator {

    public static String generateQRPh(String merchantName, String merchantCity, String amount) {
        StringBuilder qr = new StringBuilder();

        // 00: Payload Format Indicator (Fixed "01")
        qr.append("000201");

        // 01: Point of Initiation Method (Fixed "11" for Static or "12" for Dynamic)
        qr.append("010212");

        // 26: Merchant Account Information (P2M)
        // This is a placeholder. For real QR Ph, you need your actual Merchant ID/Account info
        String merchantInfo = "0015ph.com.payment0111YOUR_MID_HERE"; 
        qr.append("26").append(String.format(Locale.US, "%02d", merchantInfo.length())).append(merchantInfo);

        // 52: Merchant Category Code (Fixed "0000" if unknown)
        qr.append("52040000");

        // 53: Transaction Currency (Fixed "608" for PHP)
        qr.append("5303608");

        // 54: Transaction Amount
        if (amount != null && !amount.isEmpty()) {
            qr.append("54").append(String.format(Locale.US, "%02d", amount.length())).append(amount);
        }

        // 58: Country Code (Fixed "PH")
        qr.append("5802PH");

        // 59: Merchant Name
        qr.append("59").append(String.format(Locale.US, "%02d", merchantName.length())).append(merchantName);

        // 60: Merchant City
        qr.append("60").append(String.format(Locale.US, "%02d", merchantCity.length())).append(merchantCity);

        // 63: CRC (Cyclic Redundancy Check)
        qr.append("6304");
        String crc = calculateCRC16(qr.toString());
        qr.append(crc);

        return qr.toString();
    }

    private static String calculateCRC16(String input) {
        int crc = 0xFFFF;
        int polynomial = 0x1021;

        for (byte b : input.getBytes()) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);
                crc <<= 1;
                if (c15 ^ bit) crc ^= polynomial;
            }
        }

        crc &= 0xFFFF;
        return String.format(Locale.US, "%04X", crc);
    }
}
