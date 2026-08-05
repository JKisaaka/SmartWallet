package com.example.smartwallet.utils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatUtils {

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public static String formatKES(double amount) {
        NumberFormat fmt = NumberFormat.getInstance(new Locale("en", "KE"));
        fmt.setMinimumFractionDigits(2);
        fmt.setMaximumFractionDigits(2);
        return "KES " + fmt.format(amount);
    }

    public static String formatDate(Date date) {
        if (date == null) return "";
        return DATE_FMT.format(date);
    }

    public static String getFirstName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "User";
        return fullName.split(" ")[0];
    }
}