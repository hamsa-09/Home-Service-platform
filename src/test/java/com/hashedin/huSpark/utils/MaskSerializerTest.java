package com.hashedin.huSpark.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hashedin.huSpark.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MaskSerializerTest {

    @Test
    void masksPhoneAndEmail() throws Exception {
        User u = new User();
        u.setPhone("+911234567890");
        u.setEmail("alice@example.com");
        u.setFullName("Alice");

        ObjectMapper mapper = new ObjectMapper();
         // register JavaTime module so Instant is serializable in tests
        mapper.findAndRegisterModules();
        String json = mapper.writeValueAsString(u);

        // phone should be masked leaving last 4 digits
        assertTrue(json.contains("XXXXXX7890") || json.contains("XXXX567890"));
        // email should mask local part except first and last char -> a***e@example.com
        assertTrue(json.contains("a***e@example.com") || json.contains("a****e@example.com") || json.contains("a***@example.com"));
    }
}
