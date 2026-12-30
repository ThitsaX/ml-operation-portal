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

package com.thitsaworks.operation_portal.core.catalyst;

import org.springframework.context.annotation.ComponentScan;

import java.util.List;

@ComponentScan("com.thitsaworks.operation_portal.core.catalyst")
public class CatalystConfiguration {

    public static final String CATALYST_SETTINGS_PATH = "catalyst/settings";

    public record Settings(String adminEndpoint,
                           String feeEndpoint,
                           boolean allowNonFutureEffectiveAt,
                           List<String> schemeLevelSplitParticipantRoleNameList,
                           List<String> schemeLevelCurrencyList) {

        public Settings {

            schemeLevelSplitParticipantRoleNameList =
                schemeLevelSplitParticipantRoleNameList == null ? List.of() :
                    List.copyOf(schemeLevelSplitParticipantRoleNameList);
            schemeLevelCurrencyList =
                schemeLevelCurrencyList == null ? List.of() : List.copyOf(schemeLevelCurrencyList);
        }

        public Settings(String adminEndpoint,
                        String feeEndpoint,
                        boolean allowNonFutureEffectiveAt) {

            this(adminEndpoint, feeEndpoint, allowNonFutureEffectiveAt, List.of(), List.of());
        }

        public static Settings disabled() {

            return new Settings(null, null, false);
        }

        public boolean enabled() {

            return this.adminEndpoint != null;
        }

    }

}
