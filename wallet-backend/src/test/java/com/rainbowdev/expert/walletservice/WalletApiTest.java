package com.rainbowdev.expert.walletservice;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Runs real requests through security, controller, service and H2. */
@SpringBootTest
@AutoConfigureMockMvc
class WalletApiTest {

    private static final String PASSWORD = "password-for-test";

    @Autowired
    private MockMvc mvc;

    private final String user = "user-" + UUID.randomUUID().toString().substring(0, 8);

    @Test
    void withoutValidToken_returns401() throws Exception {
        mvc.perform(get("/api/wallets")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/wallets").header("Authorization", "Bearer abc")).andExpect(status().isUnauthorized());
    }

    @Test
    void depositAndWithdraw_changeBalanceAndHistory() throws Exception {
        String token = register(user);
        int id = walletId(token);

        change(token, id, "deposit", "50.50").andExpect(status().isOk());
        change(token, id, "withdraw", "20").andExpect(jsonPath("$.balance").value(1030.50));

        mvc.perform(get("/api/wallets/" + id + "/history").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].type").value("WITHDRAW"))
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-5", "0", "0.001", "1000001", "abc"})
    void invalidAmount_returns400(String amount) throws Exception {
        String token = register(user);
        int id = walletId(token);
        change(token, id, "deposit", amount).andExpect(status().isBadRequest());
        change(token, id, "withdraw", amount).andExpect(status().isBadRequest());
    }

    @Test
    void walletOfAnotherUser_returns404() throws Exception {
        int id = walletId(register(user));
        String stranger = register(user + "-b");
        change(stranger, id, "withdraw", "10").andExpect(status().isNotFound());
        mvc.perform(get("/api/wallets/" + id + "/history").header("Authorization", "Bearer " + stranger))
                .andExpect(status().isNotFound());
    }

    @Test
    void login_worksOnlyWithRightPassword() throws Exception {
        register(user);
        auth("login", user, PASSWORD).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        auth("login", user, "wrong-password").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Wrong username or password"));
        auth("login", "nobody", PASSWORD).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Wrong username or password"));
    }

    @Test
    void register_rejectsDuplicateNameAndShortPassword() throws Exception {
        register(user);
        auth("register", user, PASSWORD).andExpect(status().isConflict());
        auth("register", user + "-b", "short").andExpect(status().isBadRequest());
    }

    private String register(String name) throws Exception {
        return JsonPath.read(auth("register", name, PASSWORD).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions auth(String action, String name, String password) throws Exception {
        return mvc.perform(post("/api/auth/" + action).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(name, password)));
    }

    private int walletId(String token) throws Exception {
        return JsonPath.read(mvc.perform(get("/api/wallets").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString(), "$[0].id");
    }

    private ResultActions change(String token, int id, String action, String amount) throws Exception {
        return mvc.perform(put("/api/wallets/" + id + "/" + action).param("amount", amount)
                .header("Authorization", "Bearer " + token));
    }
}
