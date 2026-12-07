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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy.FeeSplit;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy.FeeSplitSet;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy.Formula;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy.FormulaSet;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetCurrentFeePolicy;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class GetCurrentFeePolicyController {

    private static final Logger LOG = LoggerFactory.getLogger(GetCurrentFeePolicyController.class);

    private final GetCurrentFeePolicy getCurrentFeePolicy;

    private final ObjectMapper objectMapper;

    @GetMapping(value = "/secured/catalyst/getCurrentFeePolicy")
    public ResponseEntity<Response> execute(@RequestParam("scenarioId") String scenarioId)
        throws DomainException, JsonProcessingException {

        LOG.info("Get Current Fee Policy Request : scenarioId=[{}]", scenarioId);

        var output = this.getCurrentFeePolicy
                         .execute(new GetCurrentFeePolicy.Input(scenarioId))
                         .response();

        var response = Response.from(
            output.id(), output.name(), output.transactionCurrency(), output.formulaSet());

        LOG.info(
            "Get Current Fee Policy Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("id") String id,
                           @JsonProperty("name") String name,
                           @JsonProperty("transactionCurrency") String transactionCurrency,
                           @JsonProperty("formulaSet") FormulaSetResponse formulaSet) {

        static Response from(Long id, String name, String currency, FormulaSet formulaSet) {

            return new Response(
                idToString(id), name, currency,
                formulaSet == null ? null : new FormulaSetResponse(formulaSet));
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FormulaSetResponse(@JsonProperty("id") String id,
                                     @JsonProperty("formulas") List<FormulaResponse> formulas) {

        private FormulaSetResponse(FormulaSet source) {

            this(
                idToString(source.id()),
                source.formulas().stream().map(FormulaResponse::new).toList());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FormulaResponse(@JsonProperty("id") String id,
                                  @JsonProperty("name") String name,
                                  @JsonProperty("amountGte") BigDecimal amountGte,
                                  @JsonProperty("type") String type,
                                  @JsonProperty("value") BigDecimal value,
                                  @JsonProperty("rounding") String rounding,
                                  @JsonProperty("feeSplitSet") FeeSplitSetResponse feeSplitSet) {

        private FormulaResponse(Formula source) {

            this(
                idToString(source.id()), source.name(), source.amountGte(), source.type(),
                source.value(), source.rounding(), source.feeSplitSet() == null ? null :
                                                       new FeeSplitSetResponse(
                                                           source.feeSplitSet()));
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeSplitSetResponse(@JsonProperty("id") String id,
                                      @JsonProperty("splits") List<FeeSplitResponse> splits) {

        private FeeSplitSetResponse(FeeSplitSet source) {

            this(
                idToString(source.id()),
                source.splits().stream().map(FeeSplitResponse::new).toList());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeSplitResponse(@JsonProperty("id") String id,
                                   @JsonProperty("role") String role,
                                   @JsonProperty("type") String type,
                                   @JsonProperty("value") BigDecimal value,
                                   @JsonProperty("isRemainderRecipient") boolean isRemainderRecipient) {

        private FeeSplitResponse(FeeSplit source) {

            this(
                idToString(source.id()), source.role(), source.type(), source.value(),
                source.isRemainderRecipient());
        }

    }

    private static String idToString(Long id) {

        return id == null ? null : id.toString();
    }

}
