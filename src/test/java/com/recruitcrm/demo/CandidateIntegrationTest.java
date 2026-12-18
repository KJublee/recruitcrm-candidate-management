package com.recruitcrm.demo;

import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import com.recruitcrm.demo.model.CandidateStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CandidateIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/candidates";
    }

    @Test
    @DisplayName("Complete candidate lifecycle: Create -> Read -> Search -> Update -> Delete -> Verify 404")
    void testCompleteCandidateLifecycle() {
        // 1. Create candidate
        CandidateRequestDTO createRequest = new CandidateRequestDTO(
                "Grace", "Hopper", "grace.hopper@integration.test", "+1-202-555-0199",
                "Computer Scientist & Architect", 15, CandidateStatus.OFFERED,
                new HashSet<>(Arrays.asList("Compilers", "COBOL", "Systems")),
                "Arlington, VA", new BigDecimal("190000.00"), "Pioneer in computing"
        );

        ResponseEntity<CandidateResponseDTO> createResponse = restTemplate.postForEntity(
                getBaseUrl(), createRequest, CandidateResponseDTO.class
        );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        Long candidateId = createResponse.getBody().getId();
        assertThat(candidateId).isNotNull();
        assertThat(createResponse.getBody().getEmail()).isEqualTo("grace.hopper@integration.test");

        // 2. Read candidate by ID
        ResponseEntity<CandidateResponseDTO> getResponse = restTemplate.getForEntity(
                getBaseUrl() + "/" + candidateId, CandidateResponseDTO.class
        );
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getFullName()).isEqualTo("Grace Hopper");

        // 3. Search candidate by keyword
        ResponseEntity<String> searchResponse = restTemplate.getForEntity(
                getBaseUrl() + "?search=Hopper", String.class
        );
        assertThat(searchResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(searchResponse.getBody()).contains("grace.hopper@integration.test");

        // 4. Update candidate
        createRequest.setCurrentTitle("Distinguished Systems Fellow");
        createRequest.setStatus(CandidateStatus.HIRED);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CandidateRequestDTO> updateEntity = new HttpEntity<>(createRequest, headers);

        ResponseEntity<CandidateResponseDTO> updateResponse = restTemplate.exchange(
                getBaseUrl() + "/" + candidateId, HttpMethod.PUT, updateEntity, CandidateResponseDTO.class
        );
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateResponse.getBody()).isNotNull();
        assertThat(updateResponse.getBody().getCurrentTitle()).isEqualTo("Distinguished Systems Fellow");
        assertThat(updateResponse.getBody().getStatus()).isEqualTo(CandidateStatus.HIRED);

        // 5. Delete candidate
        restTemplate.delete(getBaseUrl() + "/" + candidateId);

        // 6. Verify 404 Not Found after deletion
        ResponseEntity<String> afterDeleteResponse = restTemplate.getForEntity(
                getBaseUrl() + "/" + candidateId, String.class
        );
        assertThat(afterDeleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
