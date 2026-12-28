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
import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.type.ApprovalActionType;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicyScheduleRemovalApproval;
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

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class ProcessRatePolicyScheduleRemovalApprovalController {

    private static final Logger LOG = LoggerFactory.getLogger(
        ProcessRatePolicyScheduleRemovalApprovalController.class);

    private final ProcessRatePolicyScheduleRemovalApproval processRatePolicyScheduleRemovalApproval;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/processRatePolicyScheduleRemovalApproval")
    public ResponseEntity<Response> execute(@Valid @RequestBody Request request)
        throws JsonProcessingException, DomainException {

        LOG.info(
            "Process Rate Policy Schedule Removal Approval : [{}]",
            this.objectMapper.writeValueAsString(request));

        UserContext userContext = (UserContext) SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication()
                                                    .getDetails();
        var output = this.processRatePolicyScheduleRemovalApproval.execute(
            new ProcessRatePolicyScheduleRemovalApproval.Input(
                new ApprovalRequestId(Long.parseLong(request.approvalRequestId())),
                request.action(), userContext.userId()));
        var response = new Response(output.approvalRequestId().getEntityId().toString());

        LOG.info(
            "Process Rate Policy Schedule Removal Approval Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Request(@NotBlank @Pattern(regexp = "\\d+") @JsonProperty("approvalRequestId") String approvalRequestId,
                          @NotNull @JsonProperty("action") ApprovalActionType action)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("approvalRequestId") String approvalRequestId)
        implements Serializable { }

}
