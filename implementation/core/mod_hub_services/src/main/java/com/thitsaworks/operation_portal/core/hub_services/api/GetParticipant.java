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
package com.thitsaworks.operation_portal.core.hub_services.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

public class GetParticipant {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Request(String participantName) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(String name,
                           String description,
                           String id,
                           String created,
                           int isActive,
                           Links links,
                           List<Account> accounts,
                           int isProxy) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Links(String self) { }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Account(int id,
                              String ledgerAccountType,
                              String currency,
                              int isActive,
                              String createdDate,
                              String createdBy) {

        }

    }

}

