package edu.sst.independentmakersmarketplace;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test")
@AutoConfigureMockMvc
class MarketplaceApiTest {
    @Autowired MockMvc mvc;

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, String body) {
        return builder.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void sampleWalkthroughAndErrors() throws Exception {
        String profile = """
                {"shopName":"Clay Studio","email":"clay@example.test",
                 "description":"Makes ceramic kitchenware","categories":["ceramics"]}""";
        String body = mvc.perform(json(post("/api/profiles"), profile))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.id");

        mvc.perform(json(post("/api/profiles"), profile.replace("clay@", "CLAY@")))
                .andExpect(status().isConflict());

        String listing = """
                {"name":"Glazed tea mug","description":"Handmade blue stoneware mug",
                 "tags":["drinkware"],"sellerId":%d}""".formatted(id);
        mvc.perform(json(post("/api/listings"), listing)).andExpect(status().isCreated());

        mvc.perform(get("/api/profiles/search").param("tag", "CERAMICS"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "DrinkWare"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "drink"))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/listings/by-owner/{id}", id))
                .andExpect(jsonPath("$[0].name").value("Glazed tea mug"));
        mvc.perform(get("/api/listings/by-owner/999")).andExpect(status().isNotFound());

        mvc.perform(json(patch("/api/profiles/{id}", id), "{\"shopName\":\"Clay Co\"}"))
                .andExpect(jsonPath("$.shopName").value("Clay Co"))
                .andExpect(jsonPath("$.email").value("clay@example.test"));
        mvc.perform(json(patch("/api/profiles/{id}", id), "{\"shopName\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/listings"), "{}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/999")).andExpect(status().isNotFound());
    }
}
