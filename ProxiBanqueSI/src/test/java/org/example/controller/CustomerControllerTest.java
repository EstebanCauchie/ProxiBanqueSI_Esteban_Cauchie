package org.example.controller;

import org.example.dto.CustomerCreateDto;
import org.example.dto.CustomerDto;
import org.example.dto.CustomerUpdateDto;
import org.example.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createCustomerShouldReturnCreatedDto() throws Exception {
        given(customerService.createCustomer(any(CustomerCreateDto.class)))
                .willReturn(new CustomerDto(1L, "Dupont", "Jean", List.of()));

        mvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "lastName": "Dupont",
                                    "firstName": "Jean"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Dupont"));
    }

    @Test
    void getCustomerByIdShouldReturn404WhenMissing() throws Exception {
        given(customerService.getCustomer(99L)).willReturn(Optional.empty());

        mvc.perform(get("/customers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAndDeleteCustomerShouldWork() throws Exception {
        given(customerService.updateCustomer(eq(1L), any(CustomerUpdateDto.class)))
                .willReturn(Optional.of(new CustomerDto(1L, "Durand", "Jean", List.of())));
        given(customerService.deleteCustomer(1L)).willReturn(true);

        mvc.perform(patch("/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "lastName": "Durand"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Durand"));

        mvc.perform(delete("/customers/1"))
                .andExpect(status().isNoContent());
    }
}
