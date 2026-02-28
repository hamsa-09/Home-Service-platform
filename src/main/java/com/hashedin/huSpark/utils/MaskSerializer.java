package com.hashedin.huSpark.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * Simple serializer to mask phone/email values in API responses.
 * - For phones: keeps last 4 digits, masks rest with X
 * - For emails: masks local-part leaving first and last char, keeps domain
 */
public class MaskSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        String out = value;
        if (value.contains("@")) {
            // email
            String[] parts = value.split("@", 2);
            String local = parts[0];
            String domain = parts.length > 1 ? parts[1] : "";
            if (local.length() <= 2) {
                out = "*" + "@" + domain;
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(local.charAt(0));
                for (int i = 1; i < local.length() - 1; i++) sb.append('*');
                sb.append(local.charAt(local.length() - 1));
                out = sb.toString() + "@" + domain;
            }
        } else {
            // phone-like: keep last 4 digits
            String digits = value.replaceAll("\\D", "");
            if (digits.length() <= 4) {
                out = digits;
            } else {
                int keep = 4;
                int maskLen = digits.length() - keep;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < maskLen; i++) sb.append('X');
                sb.append(digits.substring(maskLen));
                out = sb.toString();
            }
        }

        gen.writeString(out);
    }
}
