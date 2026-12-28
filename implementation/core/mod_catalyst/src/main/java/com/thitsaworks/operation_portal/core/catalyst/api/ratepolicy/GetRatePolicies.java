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

public final class GetRatePolicies {

    private GetRatePolicies() { }

    public record Request(String ratePair) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<RatePolicy> ratePolicies) {

        public Response {
            ratePolicies = ratePolicies == null ? List.of() : ratePolicies;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RatePolicy(String policyId,
                             String policyName,
                             String ratePair,
                             String rounding,
                             List<Schedule> schedules) {

        public RatePolicy {
            schedules = schedules == null ? List.of() : schedules;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Schedule(String scheduleId,
                           String status,
                           BigDecimal rate,
                           String effectiveAt) { }
}
