package eu.europa.ec.leos.services.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.HtmlUtils;

public class XssUtils {
    public static String sanitize(String value) {
        if (StringUtils.isBlank(value) || isHtmlEncoded(value)) {
            return value;
        }
        return HtmlUtils.htmlEscape(value);
    }

    public static boolean isHtmlEncoded(String input) {
        String decodedString = HtmlUtils.htmlUnescape(input);
        return !decodedString.equals(input);
    }
}
