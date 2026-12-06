package com.hitorro.haassistant;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.core.SpringVersion;

/** HAASST-2: the resolved Spring Framework must include the security fixes (>= 6.2.19). */
class DependencyVersionsTest {

    private static int[] parse(String v) {
        String[] p = v.split("[.-]");
        return new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])};
    }

    @Test
    void spring_framework_is_at_least_6_2_19() {
        String v = SpringVersion.getVersion();
        int[] a = parse(v);
        int[] min = {6, 2, 19};
        boolean ok = false;
        for (int i = 0; i < 3; i++) {
            if (a[i] != min[i]) { ok = a[i] > min[i]; break; }
            if (i == 2) ok = true;
        }
        assertTrue(ok, "spring-core resolves to " + v + ", expected >= 6.2.19");
    }
}
