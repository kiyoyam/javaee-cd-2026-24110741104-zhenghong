package com.campus.errand.util;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/** 请求参数与常用类型转换。 */
public final class WebUtil {

    private WebUtil() {
    }

    public static String str(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static long lng(HttpServletRequest req, String name, long def) {
        try {
            return Long.parseLong(str(req, name));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static int intVal(HttpServletRequest req, String name, int def) {
        try {
            return Integer.parseInt(str(req, name));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static BigDecimal decimal(HttpServletRequest req, String name) {
        try {
            return new BigDecimal(str(req, name));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
