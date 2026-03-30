package com.reconciliation.support;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

public final class ValueComparer {

    private ValueComparer() {
    }

    public static boolean areEqual(Object source, Object target) {
        if (source == null && target == null) {
            return true;
        }
        if (source == null || target == null) {
            return false;
        }
        if (source instanceof byte[] a && target instanceof byte[] b) {
            return Arrays.equals(a, b);
        }
        if (source instanceof Number s && target instanceof Number t) {
            return toBigDecimal(s).compareTo(toBigDecimal(t)) == 0;
        }
        if (source instanceof CharSequence || target instanceof CharSequence) {
            return Objects.equals(normalizeString(source), normalizeString(target));
        }
        return Objects.equals(source, target);
    }

    private static BigDecimal toBigDecimal(Number n) {
        if (n instanceof BigDecimal bd) {
            return bd;
        }
        if (n instanceof Double d) {
            return BigDecimal.valueOf(d);
        }
        if (n instanceof Float f) {
            return BigDecimal.valueOf(f.doubleValue());
        }
        return new BigDecimal(n.toString());
    }

    public static int compareKeyParts(Object a, Object b) {
        String sa = keySortString(a);
        String sb = keySortString(b);
        return sa.compareTo(sb);
    }

    private static String keySortString(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        if (value instanceof Number n) {
            return toBigDecimal(n).toPlainString();
        }
        return normalizeString(value);
    }

    private static String normalizeString(Object value) {
        return value.toString().trim();
    }
}
