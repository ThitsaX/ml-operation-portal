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

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan("com.thitsaworks.operation_portal.core.catalyst")
public class CatalystConfiguration {

    private static final String DEFAULT_ADMIN_ENDPOINT = "http://catalyst-admin.invalid/";

    private static final String DEFAULT_FEE_ENDPOINT = "http://catalyst-fee.invalid/";

    @Bean
    public Settings catalystSettings() {

        return new Settings(
            endpointOrDefault("CATALYST_ADMIN_ENDPOINT", DEFAULT_ADMIN_ENDPOINT),
            endpointOrDefault("CATALYST_FEE_ENDPOINT", DEFAULT_FEE_ENDPOINT));
    }

    private static String endpointOrDefault(String property, String defaultEndpoint) {

        var endpoint = System.getProperty(property);
        return endpoint == null || endpoint.isBlank() ? defaultEndpoint : endpoint;
    }

    public record Settings(String adminEndpoint, String feeEndpoint) { }
}
