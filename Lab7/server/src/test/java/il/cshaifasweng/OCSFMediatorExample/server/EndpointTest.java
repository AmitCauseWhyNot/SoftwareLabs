package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Endpoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EndpointTest {
    @Test void acceptsSeparateFieldsOrPastedServerAddress() {
        assertEquals(new Endpoint("100.77.1.2", 7300), Endpoint.parse(" 100.77.1.2:7300 ", "3000"));
        assertEquals(new Endpoint("my-pc", 65535), Endpoint.parse("my-pc", " 65535 "));
        assertEquals(new Endpoint("::1", 3000), Endpoint.parse("::1", "3000"));
        assertEquals(new Endpoint("::1", 7300), Endpoint.parse("[::1]:7300", "3000"));
    }

    @Test void rejectsInvalidAddressesAndPorts() {
        for (String input : new String[]{"", "two words", "https://host:7300", ":3000", "host:",
                "host:abc", "host:2999", "host:65536", "[::1", "[::1]:", "host:123:456"}) {
            assertThrows(IllegalArgumentException.class, () -> Endpoint.parse(input, "7300"), input);
        }
        for (String port : new String[]{"", "2999", "65536", "abc"}) {
            assertThrows(IllegalArgumentException.class, () -> Endpoint.parse("localhost", port));
        }
    }
}
