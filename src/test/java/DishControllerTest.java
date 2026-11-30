package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.Main;
import org.example.dto.DishRequest;
import org.example.dto.DishResponse;
import org.example.model.DishCategory;
import org.example.service.DishService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = Main.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class DishControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DishService dishService;

    @Test
    void shouldReturnAllDishes() throws Exception {
        DishResponse response = new DishResponse(1L, "Pasta", DishCategory.SECOND_COURSE, 500.0, 300, true);
        when(dishService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/dishes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Pasta"));
    }

    @Test
    void shouldCreateDish() throws Exception {
        DishRequest request = new DishRequest("Pizza", DishCategory.SECOND_COURSE, 700.0, 400);
        DishResponse response = new DishResponse(1L, "Pizza", DishCategory.SECOND_COURSE, 700.0, 400, true);

        when(dishService.create(any(DishRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/dishes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pizza"));
    }
} 