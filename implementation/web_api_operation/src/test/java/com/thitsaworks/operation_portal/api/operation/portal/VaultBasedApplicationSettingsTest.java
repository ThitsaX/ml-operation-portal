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
package com.thitsaworks.operation_portal.api.operation.portal;

import com.thitsaworks.operation_portal.component.infra.vault.Vault;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.CatalystConfiguration;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenarioList;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VaultBasedApplicationSettingsTest {

    private final VaultBasedApplicationSettings applicationSettings = new VaultBasedApplicationSettings();

    @Test
    void skipsFeeVaultReadWhenDisabled() {

        var settings = this.applicationSettings.catalystSettings(null, "false");
        assertFalse(settings.enabled());

        var client = new CatalystClient(settings);
        var failure = assertThrows(CatalystException.class,
            () -> client.getScenarios(new GetScenarioList.Request(null, null, null)));
        assertEquals(CatalystErrors.FEE_DISABLED, failure.getErrorMessage());
    }

    @Test
    void loadsFeeEndpointsAndTimingFlagFromVaultWhenEnabled() {

        var settings = new CatalystConfiguration.Settings(
            "http://catalyst-admin:8080/", "http://catalyst-fee:8081/", true,
            List.of("payerFeeCatalyst", "payeeFeeCatalyst", "schemeFeeCatalyst"), List.of("GNF", "USD"));
        var vault = new Vault("http://localhost:8200", "test-token", "operation_portal") {
            @Override
            public <T> T get(String path, Class<T> template) {
                assertEquals("catalyst/settings", path);
                return template.cast(settings);
            }
        };

        assertEquals(settings, this.applicationSettings.catalystSettings(vault, "true"));
    }

    @Test
    void defaultsMissingSchemeCurrenciesToAnEmptyList() {
        var settings = new CatalystConfiguration.Settings(
            "http://catalyst-admin:8080/", "http://catalyst-fee:8081/", true, List.of("payerFeeCatalyst"), null);

        assertEquals(List.of(), settings.schemeLevelCurrencyList());
    }
}
