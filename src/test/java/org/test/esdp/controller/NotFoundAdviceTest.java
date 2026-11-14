package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotFoundAdviceTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SampleController())
                .setControllerAdvice(new NotFoundAdvice())
                .build();
    }

    @Test
    void notNumericPathIdIsNotFound() throws Exception {
        mockMvc.perform(get("/sample/abc")).andExpect(status().isNotFound());
    }

    @Test
    void numericPathIdIsOk() throws Exception {
        mockMvc.perform(get("/sample/5")).andExpect(status().isOk());
    }

    @Test
    void notNumericRequestParamStaysBadRequest() throws Exception {
        mockMvc.perform(get("/sample/5").param("page", "abc")).andExpect(status().isBadRequest());
    }

    @Controller
    static class SampleController {

        @GetMapping("/sample/{id}")
        @ResponseBody
        String sample(@PathVariable Long id, @RequestParam(defaultValue = "0") int page) {
            return "ok";
        }
    }
}
