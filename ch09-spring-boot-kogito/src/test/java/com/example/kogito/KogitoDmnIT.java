package com.example.kogito;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DecisionServiceApplication.class)
@AutoConfigureMockMvc
class KogitoDmnIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ScoringFacade scoringFacade;

    @Test
    void generatedEndpointEvaluatesLoanApprovalModel() throws Exception {
        mvc.perform(post("/Loan approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"Applicant": {"Age": 34, "Credit score": 740, "Debt to income": 0.25}, "Requested amount": 20000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['Risk category']").value("Medium"))
                .andExpect(jsonPath("$.Approval").value("Approved"));
    }

    @Test
    void scoringFacadeCallsGeneratedDecisionModelsBean() {
        Object approval = scoringFacade.approval(Map.of(
                "Applicant", Map.of("Age", 34, "Credit score", 780, "Debt to income", 0.20),
                "Requested amount", 25_000
        ));
        assertEquals("Approved", approval);
    }
}
