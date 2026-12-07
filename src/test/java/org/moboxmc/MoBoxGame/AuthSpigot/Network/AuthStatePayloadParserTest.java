package org.moboxmc.MoBoxGame.AuthSpigot.Network;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class AuthStatePayloadParserTest {
    private final AuthStatePayloadParser parser = new AuthStatePayloadParser();

    @Test
    public void parsesExactAuthSuccessPayload() {
        UUID playerId = UUID.fromString("12345678-1234-5678-9abc-def012345678");
        UUID parsed = parser.parseAuthSuccess(bytes("v1|AUTH_SUCCESS|" + playerId));

        assertEquals(playerId,parsed);
    }

    @Test
    public void rejectsWrongVersionOrAction() {
        String playerId = "12345678-1234-5678-9abc-def012345678";

        assertNull(parser.parseAuthSuccess(bytes("v2|AUTH_SUCCESS|" + playerId)));
        assertNull(parser.parseAuthSuccess(bytes("v1|AUTH_FAILURE|" + playerId)));
    }

    @Test
    public void rejectsExtraFieldsAndInvalidUuid() {
        assertNull(parser.parseAuthSuccess(bytes(
                "v1|AUTH_SUCCESS|12345678-1234-5678-9abc-def012345678|extra")));
        assertNull(parser.parseAuthSuccess(bytes("v1|AUTH_SUCCESS|not-a-uuid")));
        assertNull(parser.parseAuthSuccess(bytes(" v1|AUTH_SUCCESS|12345678-1234-5678-9abc-def012345678")));
    }

    private byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
