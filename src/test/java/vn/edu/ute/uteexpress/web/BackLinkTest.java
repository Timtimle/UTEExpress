package vn.edu.ute.uteexpress.web;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BackLinkTest {

    @Test
    void internalPathsAreKept() {
        assertEquals("/shipments/5?tab=a", BackLink.internalOr("/shipments/5?tab=a", "/dashboard"));
    }

    @Test
    void externalTargetsAreRejected() {
        for (String target : new String[]{null, "", "https://evil.com", "//evil.com", "/\\evil.com", "/a\r\nSet-Cookie: x"}) {
            assertEquals("/dashboard", BackLink.internalOr(target, "/dashboard"));
        }
    }
}
