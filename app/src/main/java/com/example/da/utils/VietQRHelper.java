package com.example.da.utils;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class VietQRHelper {

    public static String buildVietQR(String accountNo, String bankBin, int amount, String accountName) {
        // ----- EMV / VietQR Formatting -----
        String payload =
                "000201" +                      // 00: version
                        "010212" +                      // 01: QR type (dynamic)
                        "38" +                           // 38: merchant info len
                        "620010" +
                        "A00000072701310006" +           // app ID vietQR
                        bankBin.length() + bankBin +
                        accountNo.length() + accountNo +
                        "52040000" +
                        "5303704" +                      // currency = VND
                        "540" + String.format(Locale.US, "%02d", String.valueOf(amount).length()) + amount +
                        "5802VN" +                       // VN country
                        "59" + String.format(Locale.US, "%02d", accountName.length()) + accountName +
                        "6304";                          // CRC placeholder

        // Calculate CRC16-IBM
        String crc = CRC16(payload.getBytes(StandardCharsets.UTF_8));
        return payload + crc;
    }

    private static String CRC16(byte[] bytes) {
        int crc = 0xFFFF;

        for (byte b : bytes) {
            crc ^= ((int) b & 0xFF);
            for (int i = 0; i < 8; i++) {
                if ((crc & 1) != 0)
                    crc = (crc >>> 1) ^ 0x8408;
                else
                    crc = (crc >>> 1);
            }
        }

        crc = ~crc;
        crc &= 0xFFFF;

        return String.format("%04X", crc);
    }
}
