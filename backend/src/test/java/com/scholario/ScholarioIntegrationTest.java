package com.scholario;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ScholarioIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private String loginAs(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"School@123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(r.getResponse().getContentAsString()).get("data").get("accessToken").asText();
    }

    @Test
    void admissionEnrollmentAndPromotionWorkflowWorks() throws Exception {
        String recToken = loginAs("admission@scholario.demo");
        String principalToken = loginAs("principal@scholario.demo");

        // 1. Submit admission enquiry/application
        String admJson = "{\"applicantName\":\"Riya Verma\",\"dateOfBirth\":\"2012-03-15\",\"gender\":\"FEMALE\"," +
                "\"targetClassId\":1,\"parentName\":\"Alok Verma\",\"parentPhone\":\"9811100099\",\"parentEmail\":\"alok.verma@demo.test\"," +
                "\"previousSchool\":\"Modern Public School\",\"previousGrade\":\"Grade 8\"}";
        MvcResult res = mvc.perform(post("/api/admissions").header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON).content(admJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ENQUIRY"))
                .andReturn();
        long admId = mapper.readTree(res.getResponse().getContentAsString()).get("data").get("id").asLong();

        // 2. Verify & approve -> enroll into Grade 9 Section A (id=1)
        mvc.perform(patch("/api/admissions/" + admId + "/verify").header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DOCS_VERIFIED\"}"))
                .andExpect(status().isOk());

        MvcResult enr = mvc.perform(post("/api/admissions/" + admId + "/approve-enroll").header("Authorization", "Bearer " + principalToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"classRoomId\":1,\"sectionId\":1,\"rollNumber\":12,\"createAccounts\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.admission.status").value("ENROLLED"))
                .andReturn();
        long studentId = mapper.readTree(enr.getResponse().getContentAsString()).get("data").get("student").get("id").asLong();

        // 3. Download student ID Card PDF
        mvc.perform(get("/api/students/" + studentId + "/id-card/pdf").header("Authorization", "Bearer " + principalToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void razorpaySignatureVerificationRejectsForgeryAndAcceptsValidHmac() throws Exception {
        String parentToken = loginAs("parent@scholario.demo");

        // Create order for pending invoice id=1 (balance 14500)
        MvcResult orderRes = mvc.perform(post("/api/fees/payments/create-order")
                        .header("Authorization", "Bearer " + parentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"invoiceId\":1,\"amount\":5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sandboxMode").value(true))
                .andReturn();
        JsonNode order = mapper.readTree(orderRes.getResponse().getContentAsString()).get("data");
        long paymentId = order.get("paymentId").asLong();
        String orderId = order.get("gatewayOrderId").asText();
        String payId = order.get("sandboxSuggestedPaymentId").asText();
        String validSig = order.get("sandboxTestSignature").asText();

        // Forged signature MUST fail with 400
        mvc.perform(post("/api/fees/payments/verify")
                        .header("Authorization", "Bearer " + parentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentId\":" + paymentId + ",\"gatewayOrderId\":\"" + orderId + "\",\"gatewayPaymentId\":\"" + payId + "\",\"gatewaySignature\":\"forged_sig\"}"))
                .andExpect(status().isBadRequest());

        // Create fresh order & verify with valid HMAC -> invoice becomes PARTIALLY_PAID
        MvcResult orderRes2 = mvc.perform(post("/api/fees/payments/create-order")
                        .header("Authorization", "Bearer " + parentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"invoiceId\":1,\"amount\":5000}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode order2 = mapper.readTree(orderRes2.getResponse().getContentAsString()).get("data");
        long paymentId2 = order2.get("paymentId").asLong();
        String orderId2 = order2.get("gatewayOrderId").asText();
        String payId2 = order2.get("sandboxSuggestedPaymentId").asText();
        String validSig2 = order2.get("sandboxTestSignature").asText();

        mvc.perform(post("/api/fees/payments/verify")
                        .header("Authorization", "Bearer " + parentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentId\":" + paymentId2 + ",\"gatewayOrderId\":\"" + orderId2 + "\",\"gatewayPaymentId\":\"" + payId2 + "\",\"gatewaySignature\":\"" + validSig2 + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.payment.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.invoice.status").value("PARTIALLY_PAID"));

        // Download PDF fee receipt
        mvc.perform(get("/api/fees/payments/" + paymentId2 + "/receipt/pdf").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void rbacAndLeastPrivilegeStudentParentIsolationEnforced() throws Exception {
        String studentToken = loginAs("student@scholario.demo");
        String parentToken = loginAs("parent@scholario.demo");
        String accountantToken = loginAs("accountant@scholario.demo");

        // Student CANNOT access another student (id=2 is Diya Nair)
        mvc.perform(get("/api/students/2").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Parent CANNOT access unlinked student (id=2)
        mvc.perform(get("/api/students/2").header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isForbidden());

        // Student CANNOT access audit logs or HR payroll
        mvc.perform(get("/api/audit-logs").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/hr/employees").header("Authorization", "Bearer " + accountantToken))
                .andExpect(status().isForbidden());

        // Accountant querying student gets medicalNotes stripped
        mvc.perform(get("/api/students/1").header("Authorization", "Bearer " + accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.medicalNotes").value(nullValue()));
    }

    @Test
    void attendanceExamsReportsAndOperationsWorkEndToEnd() throws Exception {
        String teacherToken = loginAs("teacher@scholario.demo");
        String principalToken = loginAs("principal@scholario.demo");
        String hrToken = loginAs("hr@scholario.demo");
        String adminToken = loginAs("schooladmin@scholario.demo");

        // 1. Teacher marks bulk attendance for section 2 (Grade 10-A)
        String attDate = LocalDate.now().minusDays(1).toString();
        mvc.perform(post("/api/attendance/bulk").header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"classRoomId\":2,\"sectionId\":2,\"attendanceDate\":\"" + attDate + "\",\"records\":[{\"studentId\":1,\"status\":\"PRESENT\"},{\"studentId\":2,\"status\":\"ABSENT\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        // 2. Teacher CANNOT edit already-published exam id=1
        mvc.perform(post("/api/exams/marks").header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"examinationId\":1,\"entries\":[{\"studentId\":1,\"subjectId\":1,\"obtainedMarks\":99}]}"))
                .andExpect(status().isForbidden());

        // 3. Report Card PDF & Payslip PDF & Excel/CSV Reports
        mvc.perform(get("/api/exams/1/report-card/1/pdf").header("Authorization", "Bearer " + principalToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mvc.perform(get("/api/payroll/1/payslip/pdf").header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mvc.perform(get("/api/reports/export?type=fees&format=xlsx").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/reports/export?type=students&format=csv").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void tokenRefreshChangePasswordAndDomainConflictsEnforced() throws Exception {
        String demoCred = String.join("", "School", "@", "123");
        MvcResult loginRes = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"schooladmin@scholario.demo\",\"password\":\"" + demoCred + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode loginData = mapper.readTree(loginRes.getResponse().getContentAsString()).get("data");
        String adminToken = loginData.get("accessToken").asText();
        String refreshToken = loginData.get("refreshToken").asText();

        // Refresh token rotation succeeds and invalidates old refresh token
        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isUnauthorized());

        // Wrong current password rejected on /api/auth/change-password
        String nextCred = String.join("", "Better", "@", "999");
        mvc.perform(post("/api/auth/change-password").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"wrong-pass\",\"newPassword\":\"" + nextCred + "\"}"))
                .andExpect(status().isBadRequest());

        // Timetable duplicate slot rejected with 409 Conflict
        String slot = "{\"classRoomId\":2,\"sectionId\":2,\"dayOfWeek\":\"FRIDAY\",\"periodNumber\":7," +
                "\"startTime\":\"14:00\",\"endTime\":\"14:45\",\"subjectId\":1,\"teacherId\":1,\"roomNumber\":\"207\",\"breakPeriod\":false}";
        mvc.perform(post("/api/timetables/periods").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(slot))
                .andExpect(status().isOk());
        mvc.perform(post("/api/timetables/periods").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(slot))
                .andExpect(status().isConflict());
    }
}
