package com.example.smartwallet;

import com.example.smartwallet.models.Transaction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MpesaSmsParser {

    /**
     * Tries to parse a single M-Pesa SMS into a Transaction.
     * Returns null if the SMS is not a recognised M-Pesa message.
     */
    public static Transaction parse(String smsBody, String userId) {
        if (smsBody == null || smsBody.isEmpty()) return null;

        // ── SENT MONEY (You sent KES X to NAME) ──────────────────────
        Pattern sentPattern = Pattern.compile(
                "You sent Ksh([\\d,]+\\.?\\d*) to (.+?) on"
        );
        Matcher sentMatcher = sentPattern.matcher(smsBody);
        if (sentMatcher.find()) {
            double amount = parseAmount(sentMatcher.group(1));
            String recipient = sentMatcher.group(2).trim();
            return new Transaction(userId, "expense",
                    "M-Pesa Transfer",
                    "Sent to " + recipient,
                    amount);
        }

        // ── RECEIVED MONEY (X sent you KES Y) ────────────────────────
        Pattern receivedPattern = Pattern.compile(
                "(.+?) sent you Ksh([\\d,]+\\.?\\d*)"
        );
        Matcher receivedMatcher = receivedPattern.matcher(smsBody);
        if (receivedMatcher.find()) {
            String sender = receivedMatcher.group(1).trim();
            double amount = parseAmount(receivedMatcher.group(2));
            return new Transaction(userId, "income",
                    "M-Pesa Received",
                    "Received from " + sender,
                    amount);
        }

        // ── PAYBILL (Pay bill KES X to BUSINESS) ─────────────────────
        Pattern paybillPattern = Pattern.compile(
                "Ksh([\\d,]+\\.?\\d*) sent to (.+?) for account"
        );
        Matcher paybillMatcher = paybillPattern.matcher(smsBody);
        if (paybillMatcher.find()) {
            double amount = parseAmount(paybillMatcher.group(1));
            String business = paybillMatcher.group(2).trim();
            return new Transaction(userId, "expense",
                    "Bills & Utilities",
                    "Paybill to " + business,
                    amount);
        }

        // ── BUY GOODS (Till number) ───────────────────────────────────
        Pattern tillPattern = Pattern.compile(
                "Ksh([\\d,]+\\.?\\d*) paid to (.+?)\\."
        );
        Matcher tillMatcher = tillPattern.matcher(smsBody);
        if (tillMatcher.find()) {
            double amount = parseAmount(tillMatcher.group(1));
            String merchant = tillMatcher.group(2).trim();
            return new Transaction(userId, "expense",
                    "Shopping",
                    "Paid to " + merchant,
                    amount);
        }

        // ── WITHDRAW (Withdraw KES X from agent) ─────────────────────
        Pattern withdrawPattern = Pattern.compile(
                "Withdraw Ksh([\\d,]+\\.?\\d*) from"
        );
        Matcher withdrawMatcher = withdrawPattern.matcher(smsBody);
        if (withdrawMatcher.find()) {
            double amount = parseAmount(withdrawMatcher.group(1));
            return new Transaction(userId, "expense",
                    "M-Pesa Charges",
                    "M-Pesa Withdrawal",
                    amount);
        }

        // ── AIRTIME (You bought KES X airtime) ───────────────────────
        Pattern airtimePattern = Pattern.compile(
                "You bought Ksh([\\d,]+\\.?\\d*) of airtime"
        );
        Matcher airtimeMatcher = airtimePattern.matcher(smsBody);
        if (airtimeMatcher.find()) {
            double amount = parseAmount(airtimeMatcher.group(1));
            return new Transaction(userId, "expense",
                    "Bills & Utilities",
                    "Airtime Purchase",
                    amount);
        }

        // ── SALARY / DEPOSIT ──────────────────────────────────────────
        Pattern depositPattern = Pattern.compile(
                "received Ksh([\\d,]+\\.?\\d*) from (.+?) on"
        );
        Matcher depositMatcher = depositPattern.matcher(smsBody);
        if (depositMatcher.find()) {
            double amount = parseAmount(depositMatcher.group(1));
            String sender = depositMatcher.group(2).trim();
            return new Transaction(userId, "income",
                    "Salary",
                    "Received from " + sender,
                    amount);
        }

        return null; // Not a recognised M-Pesa SMS
    }

    /**
     * Converts "1,234.50" → 1234.50
     */
    private static double parseAmount(String raw) {
        try {
            return Double.parseDouble(raw.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Checks if an SMS is from M-Pesa
     */
    public static boolean isMpesaSms(String sender) {
        return sender != null &&
                (sender.equalsIgnoreCase("MPESA") ||
                        sender.equalsIgnoreCase("M-PESA") ||
                        sender.contains("MPESA"));
    }
}
