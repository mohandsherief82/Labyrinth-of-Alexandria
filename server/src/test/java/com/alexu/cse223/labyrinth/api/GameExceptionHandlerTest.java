package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@Import(GameExceptionHandler.class)
class GameExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GameFacade gameFacade;

    @Test
    @DisplayName("handles IllegalArgumentException as bad request")
    void testIllegalArgumentException() throws Exception {
        when(gameFacade.listMazes()).thenThrow(new IllegalArgumentException("Invalid request"));

        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.path").value("/api/mazes"));
    }

    @Test
    @DisplayName("handles NullPointerException as bad request")
    void testNullPointerException() throws Exception {
        when(gameFacade.listMazes()).thenThrow(new NullPointerException("Missing value"));

        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Missing value"));
    }

    @Test
    @DisplayName("handles IllegalStateException as conflict")
    void testIllegalStateException() throws Exception {
        when(gameFacade.listMazes()).thenThrow(new IllegalStateException("Game has ended"));

        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("handles unexpected exceptions as internal server error")
    void testGenericException() throws Exception {
        when(gameFacade.listMazes()).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }
}
