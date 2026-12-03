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
package com.thitsaworks.operation_portal.core.catalyst.api.fee;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

public final class GetCurrentFeePolicy {

    private GetCurrentFeePolicy() { }

    public record Request(String scenarioId) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(Long id,
                           String name,
                           String transactionCurrency,
                           FormulaSet formulaSet) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FormulaSet(Long id, List<Formula> formulas) {

        public FormulaSet {
            formulas = formulas == null ? List.of() : formulas;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Formula(Long id,
                          String name,
                          BigDecimal amountGte,
                          String type,
                          BigDecimal value,
                          String rounding,
                          FeeSplitSet feeSplitSet) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeSplitSet(Long id, List<FeeSplit> splits) {

        public FeeSplitSet {
            splits = splits == null ? List.of() : splits;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeeSplit(Long id,
                           String role,
                           String type,
                           BigDecimal value,
                           boolean isRemainderRecipient) { }
}
