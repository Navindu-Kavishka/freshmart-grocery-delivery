package com.freshmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

// money rounding and formatting
public final class Money {

    private Money() {
    }

    // round to 2 decimals, half up
    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    // format as "LKR 1,234.50"
    public static String format(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0.00");
        return "LKR " + format.format(round(amount));
    }
}
