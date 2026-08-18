package com.lottery.admin.game.controller;

import com.lottery.admin.common.error.GlobalExceptionHandler;
import com.lottery.admin.config.SecurityConfig;
import com.lottery.admin.game.dto.GameRequests;
import com.lottery.admin.game.service.GameService;
import com.lottery.admin.game.service.StoreGameService;
import com.lottery.admin.security.handler.RestAccessDeniedHandler;
import com.lottery.admin.security.handler.RestAuthenticationEntryPoint;
import com.lottery.admin.security.jwt.JwtAuthenticationFilter;
import com.lottery.admin.security.jwt.JwtTokenProvider;
import com.lottery.admin.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminGameController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, RestAuthenticationEntryPoint.class,
    RestAccessDeniedHandler.class, GlobalExceptionHandler.class})
class AdminGameControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean GameService games;
    @MockitoBean StoreGameService storeGames;
    @MockitoBean JwtTokenProvider tokenProvider;
    @MockitoBean UserRepository users;

    private static final String VALID_REQUEST = """
        {
          "name": "双区数字游戏演示",
          "code": "dlt",
          "description": "双区数字选号演示",
          "ruleType": "NUMBER_GROUP",
          "unitPrice": 2,
          "ruleConfig": {
            "groups": [
              {"code":"FRONT","name":"前区","min":1,"max":35,"selectCount":5,"allowDuplicate":false},
              {"code":"BACK","name":"后区","min":1,"max":12,"selectCount":2,"allowDuplicate":false}
            ],
            "maxMultiple": 10
          }
        }
        """;

    @Test
    @WithMockUser(roles = "PLATFORM_ADMIN")
    void createWithoutRuleTypeReturnsStructuredValidationError() throws Exception {
        mvc.perform(post("/api/v1/admin/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST.replace("\"ruleType\": \"NUMBER_GROUP\",", "")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.data.fieldErrors.ruleType").value("规则类型不能为空"));
    }

    @Test
    @WithMockUser(roles = "PLATFORM_ADMIN")
    void createValidNumberGroupReachesService() throws Exception {
        mvc.perform(post("/api/v1/admin/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("SUCCESS"));
        verify(games).create(any(GameRequests.Create.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void nonPlatformAdminCannotCreateGame() throws Exception {
        mvc.perform(post("/api/v1/admin/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("AUTH_ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "PLATFORM_ADMIN")
    void invalidRuleConfigReturnsFieldError() throws Exception {
        mvc.perform(post("/api/v1/admin/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_REQUEST.replace("\"maxMultiple\": 10", "\"maxMultiple\": 101")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.data.fieldErrors['ruleConfig.maxMultiple']").value("最大模拟倍数不能大于 100"));
    }
}
