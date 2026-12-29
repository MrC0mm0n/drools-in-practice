package com.example.loan;

import com.example.loan.api.LoanServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = LoanServiceApplication.class)
@AutoConfigureMockMvc
class LoanControllerIT {

    @Autowired
    private MockMvc mvc;

    @Test
    void approvesGoodCreditViaClassicKieSession() throws Exception {
        mvc.perform(post("/api/loans/decisions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicant": {"name": "Ana", "age": 34, "creditScore": 740, "debtToIncome": 0.25}, "amount": 20000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true))
                .andExpect(jsonPath("$.reason").value("Auto-approved"));
    }

    @Test
    void approvesBatchViaRuleUnit() throws Exception {
        mvc.perform(post("/api/loans/unit/decisions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [
                                  {"applicant": {"name": "Ana", "age": 34, "creditScore": 740, "debtToIncome": 0.25}, "amount": 20000},
                                  {"applicant": {"name": "Sam", "age": 16, "creditScore": 800, "debtToIncome": 0.10}, "amount": 1000}
                                ]
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].applicant.name").value("Ana"));
    }

    @Test
    void evaluatesDmnModelViaSharedDmnRuntime() throws Exception {
        mvc.perform(post("/api/loans/dmn/decisions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicant": {"name": "Ana", "age": 34, "creditScore": 780, "debtToIncome": 0.28}, "amount": 20000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskCategory").value("Low"))
                .andExpect(jsonPath("$.approval").value("Approved"));
    }

    @Test
    void returnsProblemDetailOnInvalidInput() throws Exception {
        mvc.perform(post("/api/loans/decisions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicant": {"name": "", "age": 34, "creditScore": 740, "debtToIncome": 0.25}, "amount": -100}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }
}
