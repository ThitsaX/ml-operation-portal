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
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyAssignmentApproval;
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

import java.io.Serializable;
import java.time.Instant;

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class RequestFeePolicyAssignmentApprovalController {

    private static final Logger LOG = LoggerFactory.getLogger(
        RequestFeePolicyAssignmentApprovalController.class);

    private final RequestFeePolicyAssignmentApproval requestFeePolicyAssignmentApproval;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/requestFeePolicyAssignmentApproval")
    public ResponseEntity<Response> execute(@Valid @RequestBody Request request)
        throws JsonProcessingException, DomainException {

        LOG.info(
            "Request Fee Policy Assignment Approval : [{}]",
            this.objectMapper.writeValueAsString(request));

        UserContext userContext = (UserContext) SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication()
                                                    .getDetails();
        var output = this.requestFeePolicyAssignmentApproval.execute(
            new RequestFeePolicyAssignmentApproval.Input(
                request.scenarioId(), request.scenarioName(), request.currency(),
                request.feePolicyId(), request.feePolicyName(),
                Instant.ofEpochSecond(Long.parseLong(request.effectiveAt())),
                userContext.userId()));
        var response = new Response(output.approvalRequestId().getEntityId().toString());

        LOG.info(
            "Request Fee Policy Assignment Approval Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Request(@NotNull @JsonProperty("scenarioId") Long scenarioId,
                          @NotBlank @JsonProperty("scenarioName") String scenarioName,
                          @NotBlank @JsonProperty("currency") String currency,
                          @NotNull @JsonProperty("feePolicyId") Long feePolicyId,
                          @NotBlank @JsonProperty("feePolicyName") String feePolicyName,
                          @NotBlank @Pattern(regexp = "\\d+") @JsonProperty("effectiveAt") String effectiveAt)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("approvalRequestId") String approvalRequestId)
        implements Serializable { }

}
