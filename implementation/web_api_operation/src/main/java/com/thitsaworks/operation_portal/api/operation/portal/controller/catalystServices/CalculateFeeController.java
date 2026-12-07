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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.FeeCalculationResult;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.FeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.FeeSplit;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.Formula;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.Request;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee.Split;
import com.thitsaworks.operation_portal.usecase.operation_portal.CalculateFee;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@ConditionalOnProperty(
    name = "CATALYST_ENABLED",
    havingValue = "true")
@RequiredArgsConstructor
public class CalculateFeeController {

    private static final Logger LOG = LoggerFactory.getLogger(CalculateFeeController.class);

    private final CalculateFee calculateFee;

    private final ObjectMapper objectMapper;

    @PostMapping(value = "/secured/catalyst/calculateFee")
    public ResponseEntity<Response> execute(@Valid @RequestBody CalculateFeeRequest request)
        throws DomainException, JsonProcessingException {

        LOG.info("Calculate Fee Request : [{}]", this.objectMapper.writeValueAsString(request));

        var output = this.calculateFee.execute(new CalculateFee.Input(
            new Request(request.amount(), request.currency(), request.scenario())));
        var response = Response.from(output.response().feeCalculationResultData());

        LOG.info("Calculate Fee Response : [{}]", this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CalculateFeeRequest(@NotNull @JsonProperty("amount") BigDecimal amount,
                                      @NotBlank @JsonProperty("currency") String currency,
                                      @NotBlank @JsonProperty("scenario") String scenario)
        implements Serializable { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("feeCalculationResultData") FeeCalculationResultResponse feeCalculationResultData)
        implements Serializable {

        static Response from(FeeCalculationResult source) {

            return new Response(new FeeCalculationResultResponse(source));
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeCalculationResultResponse(@JsonProperty("transactionCurrency") String transactionCurrency,
                                               @JsonProperty("transactionAmount") BigDecimal transactionAmount,
                                               @JsonProperty("feePolicyTierName") String feePolicyTierName,
                                               @JsonProperty("feeCurrency") String feeCurrency,
                                               @JsonProperty("totalFeeAmount") BigDecimal totalFeeAmount,
                                               @JsonProperty("feeSplits") Map<String, FeeSplitResponse> feeSplits,
                                               @JsonProperty("feePolicy") FeePolicyResponse feePolicy)
        implements Serializable {

        private FeeCalculationResultResponse(FeeCalculationResult source) {

            this(
                source.transactionCurrency(), source.transactionAmount(),
                source.feePolicyTierName(), source.feeCurrency(), source.totalFeeAmount(),
                source.feeSplits() == null ? Map.of() : source
                                                            .feeSplits()
                                                            .entrySet()
                                                            .stream()
                                                            .collect(
                                                                Collectors.toMap(
                                                                    Map.Entry::getKey,
                                                                    entry -> new FeeSplitResponse(
                                                                        entry.getValue()))),
                source.feePolicy() == null ? null : new FeePolicyResponse(source.feePolicy()));
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeSplitResponse(@JsonProperty("currency") String currency,
                                   @JsonProperty("amount") BigDecimal amount)
        implements Serializable {

        private FeeSplitResponse(FeeSplit source) {

            this(source.currency(), source.amount());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeePolicyResponse(@JsonProperty("feePolicyId") String feePolicyId,
                                    @JsonProperty("scenario") String scenario,
                                    @JsonProperty("transactionCurrency") String transactionCurrency,
                                    @JsonProperty("formula") List<FormulaResponse> formula)
        implements Serializable {

        private FeePolicyResponse(FeePolicy source) {

            this(
                source.feePolicyId() == null ? null : source.feePolicyId().toString(),
                source.scenario(), source.transactionCurrency(),
                source.formula() == null ? List.of() :
                    source.formula().stream().map(FormulaResponse::new).toList());
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FormulaResponse(@JsonProperty("name") String name,
                                  @JsonProperty("gte") BigDecimal gte,
                                  @JsonProperty("type") String type,
                                  @JsonProperty("value") BigDecimal value,
                                  @JsonProperty("rounding") String rounding,
                                  @JsonProperty("splits") Map<String, SplitResponse> splits)
        implements Serializable {

        private FormulaResponse(Formula source) {

            this(
                source.name(), source.gte(), source.type(), source.value(), source.rounding(),
                source.splits() == null ? Map.of() : source
                                                         .splits()
                                                         .entrySet()
                                                         .stream()
                                                         .collect(
                                                             Collectors.toMap(
                                                                 Map.Entry::getKey,
                                                                 entry -> new SplitResponse(
                                                                     entry.getValue()))));
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SplitResponse(@JsonProperty("type") String type,
                                @JsonProperty("value") BigDecimal value,
                                @JsonProperty("isRemainderRecipient") boolean isRemainderRecipient)
        implements Serializable {

        private SplitResponse(Split source) {

            this(source.type(), source.value(), source.isRemainderRecipient());
        }

    }

}
