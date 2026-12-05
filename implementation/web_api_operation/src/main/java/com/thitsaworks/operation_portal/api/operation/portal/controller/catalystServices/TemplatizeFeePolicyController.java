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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.TemplatizeFeePolicy.Formula;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.TemplatizeFeePolicy.Request;
import com.thitsaworks.operation_portal.usecase.operation_portal.TemplatizeFeePolicy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.io.Serializable;
import java.util.List;

@RestController
@ConditionalOnProperty(name = "CATALYST_ENABLED", havingValue = "true")
@RequiredArgsConstructor
public class TemplatizeFeePolicyController {

    private static final Logger LOG = LoggerFactory.getLogger(TemplatizeFeePolicyController.class);

    private final TemplatizeFeePolicy templatizeFeePolicy;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/templatizeFeePolicy")
    public ResponseEntity<Response> execute(@Valid @RequestBody TemplatizeFeePolicyRequest request)
        throws DomainException, JsonProcessingException {

        LOG.info(
            "Templatize Fee Policy Request : [{}]",
            this.objectMapper.writeValueAsString(request));

        var output = this.templatizeFeePolicy
                         .execute(new TemplatizeFeePolicy.Input(new Request(request.feePolicyId())))
                         .response();
        var response = new Response(
            output.name(), output.transactionCurrency(),
            output.formulas().stream().map(FormulaResponse::new).toList());

        LOG.info(
            "Templatize Fee Policy Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TemplatizeFeePolicyRequest(@NotNull @JsonProperty("feePolicyId") Long feePolicyId)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("name") String name,
                           @JsonProperty("transactionCurrency") String transactionCurrency,
                           @JsonProperty("formulas") List<FormulaResponse> formulas)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FormulaResponse(@JsonProperty("name") String name,
                                  @JsonProperty("amountGte") java.math.BigDecimal amountGte,
                                  @JsonProperty("type") String type,
                                  @JsonProperty("value") java.math.BigDecimal value,
                                  @JsonProperty("rounding") String rounding,
                                  @JsonProperty("feeSplitSetId") String feeSplitSetId)
        implements Serializable {

        private FormulaResponse(Formula source) {

            this(
                source.name(), source.amountGte(), source.type(), source.value(), source.rounding(),
                source.feeSplitSetId() == null ? null : source.feeSplitSetId().toString());
        }

    }

}
