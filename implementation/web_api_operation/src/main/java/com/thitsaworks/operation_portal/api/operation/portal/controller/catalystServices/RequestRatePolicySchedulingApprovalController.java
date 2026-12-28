/*
 * Copyright (c) 2024-2026 ThitsaWorks Pte. Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.thitsaworks.operation_portal.api.operation.portal.controller.catalystServices;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.api.operation.portal.security.UserContext;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.RequestRatePolicySchedulingApproval;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class RequestRatePolicySchedulingApprovalController {

    private static final Logger LOG = LoggerFactory.getLogger(
        RequestRatePolicySchedulingApprovalController.class);

    private final RequestRatePolicySchedulingApproval requestRatePolicySchedulingApproval;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/requestRatePolicySchedulingApproval")
    public ResponseEntity<Response> execute(@Valid @RequestBody Request request)
        throws JsonProcessingException, DomainException {

        LOG.info(
            "Request Rate Policy Scheduling Approval : [{}]",
            this.objectMapper.writeValueAsString(request));

        UserContext userContext = (UserContext) SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication()
                                                    .getDetails();
        var output = this.requestRatePolicySchedulingApproval.execute(
            new RequestRatePolicySchedulingApproval.Input(
                request.ratePair(), request.ratePolicyId(), request.ratePolicyName(), request.rate(),
                parseEffectiveAt(request.effectiveAt()),
                userContext.userId()));
        var response = new Response(output.approvalRequestId().getEntityId().toString());

        LOG.info(
            "Request Rate Policy Scheduling Approval Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private static Instant parseEffectiveAt(String effectiveAt) {
        try {
            return Instant.ofEpochSecond(Long.parseLong(effectiveAt));
        } catch (NumberFormatException | DateTimeException exception) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "effectiveAt must be a valid Unix epoch-second string", exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Request(@NotBlank @JsonProperty("ratePair") String ratePair,
                          @NotBlank @Pattern(regexp = "\\d+") @JsonProperty("ratePolicyId") String ratePolicyId,
                          @NotBlank @JsonProperty("ratePolicyName") String ratePolicyName,
                          @NotNull @JsonProperty("rate") BigDecimal rate,
                          @NotBlank @Pattern(regexp = "\\d+") @JsonProperty("effectiveAt") String effectiveAt)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("approvalRequestId") String approvalRequestId)
        implements Serializable { }

}
