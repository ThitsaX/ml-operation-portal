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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.api.operation.portal.security.UserContext;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.FormulaInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.PolicyInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.SplitInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@ConditionalOnProperty(name = "CATALYST_ENABLED", havingValue = "true")
@RequiredArgsConstructor
public class RequestFeePolicyCreationApprovalController {

    private static final Logger LOG = LoggerFactory.getLogger(
        RequestFeePolicyCreationApprovalController.class);

    private final RequestFeePolicyCreationApproval requestFeePolicyCreationApproval;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/requestFeePolicyCreationApproval")
    public ResponseEntity<Response> execute(@Valid @RequestBody Request request)
        throws JsonProcessingException, DomainException {

        LOG.info(
            "Request Fee Policy Creation Approval : [{}]",
            this.objectMapper.writeValueAsString(request));

        UserContext userContext = (UserContext) SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication()
                                                    .getDetails();
        var output = this.requestFeePolicyCreationApproval.execute(
            new RequestFeePolicyCreationApproval.Input(
                request.scenarioId(), request.scenarioName(), request.currency(),
                request.policyInfo().toInput(),
                Instant.ofEpochSecond(Long.parseLong(request.effectiveAt())),
                userContext.userId()));
        var response = new Response(output.approvalRequestId().getEntityId().toString());

        LOG.info(
            "Request Fee Policy Creation Approval Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Request(@NotNull @JsonProperty("scenarioId") Long scenarioId,
                          @NotBlank @JsonProperty("scenarioName") String scenarioName,
                          @NotBlank @JsonProperty("currency") String currency,
                          @NotNull @Valid @JsonProperty("policyInfo") Policy policyInfo,
                          @NotBlank @Pattern(regexp = "\\d+") @JsonProperty("effectiveAt") String effectiveAt)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Split(@NotBlank @JsonProperty("role") String role,
                        @NotBlank @JsonProperty("type") String type,
                        @NotNull @JsonProperty("value") BigDecimal value,
                        @NotNull @JsonProperty("isRemainderRecipient") Boolean isRemainderRecipient)
        implements Serializable {

        private SplitInfo toInput() {

            return new SplitInfo(this.role, this.type, this.value, this.isRemainderRecipient);
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Policy(@NotBlank @JsonProperty("name") String name,
                         @NotBlank @JsonProperty("transactionCurrency") String transactionCurrency,
                         @NotEmpty @Valid @JsonProperty("formulaInfoList") List<@NotNull Formula> formulaInfoList)
        implements Serializable {

        private PolicyInfo toInput() {

            return new PolicyInfo(
                this.name, this.transactionCurrency,
                this.formulaInfoList.stream().map(Formula::toInput).toList());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Formula(@NotBlank @JsonProperty("name") String name,
                          @NotNull @JsonProperty("amountGte") BigDecimal amountGte,
                          @NotBlank @JsonProperty("type") String type,
                          @NotNull @JsonProperty("value") BigDecimal value,
                          @NotBlank @JsonProperty("rounding") String rounding,
                          @JsonProperty("feeSplitSetId") Long feeSplitSetId,
                          @Valid @JsonProperty("splitSetInfoList")
                          List<@NotNull Split> splitSetInfoList)
        implements Serializable {

        @JsonIgnore
        @AssertTrue(message = "provide either a nonempty splitSetInfoList or an existing feeSplitSetId")
        public boolean isFeeSplitSetValid() {

            return this.feeSplitSetId == null
                ? this.splitSetInfoList != null && !this.splitSetInfoList.isEmpty()
                : this.splitSetInfoList == null;
        }

        private FormulaInfo toInput() {

            return new FormulaInfo(
                this.name, this.amountGte, this.type, this.value, this.rounding,
                this.feeSplitSetId, this.splitSetInfoList == null ? null :
                    this.splitSetInfoList.stream().map(Split::toInput).toList());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("approvalRequestId") String approvalRequestId)
        implements Serializable { }

}
