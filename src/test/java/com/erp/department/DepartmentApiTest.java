package com.erp.department;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Runs against the database configured in application.properties (with sample data loaded).
 * Covers the normal flow and the exception flows for 4.1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DepartmentApiTest {

    @Autowired MockMvc mvc;

    static final RequestPostProcessor ADMIN = oidcLogin()
            .idToken(t -> t.claim("email", "admin@example.com"))
            .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    static final RequestPostProcessor USER = oidcLogin()
            .idToken(t -> t.claim("email", "user@example.com"))
            .authorities(new SimpleGrantedAuthority("ROLE_USER"));

    private String json(String name, Object capacity) {
        return "{\"name\":\"" + name + "\",\"capacity\":" + capacity + "}";
    }

    @Test @Order(1)
    void notLoggedInGets401() throws Exception {
        mvc.perform(get("/api/departments")).andExpect(status().isUnauthorized());
    }

    @Test @Order(2)
    void normalUserCanReadButNotWrite() throws Exception {
        mvc.perform(get("/api/departments").with(USER)).andExpect(status().isOk());
        mvc.perform(get("/api/departments/1/employees").with(USER))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(post("/api/departments").with(USER).contentType(MediaType.APPLICATION_JSON)
                .content(json("Library", 3))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/departments/5").with(USER)).andExpect(status().isForbidden());
    }

    @Test @Order(3)
    void adminFullCrud() throws Exception {
        String loc = mvc.perform(post("/api/departments").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Library", 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Library"))
                .andReturn().getResponse().getContentAsString();
        int id = Integer.parseInt(loc.replaceAll(".*\"departmentId\":(\\d+).*", "$1"));

        mvc.perform(put("/api/departments/" + id).with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                .content(json("Central Library", 8)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.capacity").value(8));

        mvc.perform(delete("/api/departments/" + id).with(ADMIN)).andExpect(status().isNoContent());
        mvc.perform(get("/api/departments/" + id).with(ADMIN)).andExpect(status().isNotFound());
    }

    @Test @Order(4)
    void exceptionFlows() throws Exception {
        // validation
        mvc.perform(post("/api/departments").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                .content(json("", 0))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/departments").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                .content(json("X", "\"abc\""))).andExpect(status().isBadRequest());
        // duplicate name
        mvc.perform(post("/api/departments").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                .content(json("admin", 3))).andExpect(status().isConflict());
        // capacity below current employees (Admin has 2)
        mvc.perform(put("/api/departments/1").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                .content(json("Admin", 1))).andExpect(status().isConflict());
        // delete department with employees
        mvc.perform(delete("/api/departments/1").with(ADMIN)).andExpect(status().isConflict());
        // not found
        mvc.perform(get("/api/departments/9999/employees").with(USER)).andExpect(status().isNotFound());
        mvc.perform(get("/api/departments/abc").with(USER)).andExpect(status().isBadRequest());
    }
}
