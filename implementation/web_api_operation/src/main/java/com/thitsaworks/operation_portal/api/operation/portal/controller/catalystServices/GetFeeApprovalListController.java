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
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetFeeApprovalList;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class GetFeeApprovalListController {

    private static final Logger LOG = LoggerFactory.getLogger(GetFeeApprovalListController.class);

    private final GetFeeApprovalList getFeeApprovalList;

    private final ObjectMapper objectMapper;

    @GetMapping(value = "/secured/catalyst/getFeeApprovalList")
    public ResponseEntity<Response> execute() throws DomainException, JsonProcessingException {

        var output = this.getFeeApprovalList.execute(new GetFeeApprovalList.Input());
        var response = new Response(output
                                        .pendingApprovalList()
                                        .stream()
                                        .sorted(Comparator
                                                    .comparing(
                                                        GetFeeApprovalList.Output.FeeApproval::requestedDateTime)
                                                    .reversed())
                                        .map(FeeApproval::new)
                                        .toList());

        LOG.info(
            "Get Fee Approval List Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("pendingApprovalList") List<FeeApproval> pendingApprovalList)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeApproval(@JsonProperty("approvalRequestId") String approvalRequestId,
                              @JsonProperty("requestedAction") String requestedAction,
                              @JsonProperty("scenario") String scenario,
                              @JsonProperty("currency") String currency,
                              @JsonProperty("policyTarget") String policyTarget,
                              @JsonProperty("requestedBy") String requestedBy,
                              @JsonProperty("requestedDateTime") long requestedDateTime,
                              @JsonProperty("respondedBy") String respondedBy,
                              @JsonProperty("respondedDateTime") Long respondedDateTime,
                              @JsonProperty("action") String action,
                              @JsonProperty("requestCategory") String requestCategory,
                              @JsonProperty("applicationStatus") String applicationStatus)
        implements Serializable {

        private FeeApproval(GetFeeApprovalList.Output.FeeApproval approval) {

            this(
                approval.approvalRequestId().getEntityId().toString(), approval.requestedAction(),
                approval.scenario(), approval.currency(), approval.policyTarget(),
                approval.requestedBy(), approval.requestedDateTime().getEpochSecond(),
                approval.respondedBy(), approval.respondedDateTime() == null ? null :
                                            approval.respondedDateTime().getEpochSecond(),
                approval.action().name(), approval.requestCategory(), switch (approval.action()) {
                    case PENDING -> "Awaiting approval";
                    case APPROVED -> "Applied";
                    case REJECTED -> "Rejected";
                });
        }

    }

}
