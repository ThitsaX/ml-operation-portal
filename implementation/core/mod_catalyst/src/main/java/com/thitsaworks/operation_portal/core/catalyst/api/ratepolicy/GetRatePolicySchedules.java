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
package com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

public final class GetRatePolicySchedules {

    private GetRatePolicySchedules() { }

    public record Request(String ratePair) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<RatePolicySchedule> ratePolicySchedules) {

        public Response {
            ratePolicySchedules = ratePolicySchedules == null ? List.of() : ratePolicySchedules;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RatePolicySchedule(String id,
                                     String ratePair,
                                     String ratePolicyId,
                                     String policyName,
                                     String rounding,
                                     BigDecimal rate,
                                     String effectiveAt,
                                     String status) { }
}
