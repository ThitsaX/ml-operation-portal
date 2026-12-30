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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetCurrencyList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRoundingTypeList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetSchemeLevelCurrencyList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetSchemeLevelSplitParticipantRoleNameList;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GetCatalystConfigurationListsControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void returnsCurrenciesUsingTheCatalystResponseShape() throws Exception {

        var controller = new GetCurrencyListController(
            input -> new GetCurrencyList.Output(List.of("GNF", "USD")), this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getCurrencyList"))
           .andExpect(status().isOk())
           .andExpect(content().json("[\"GNF\",\"USD\"]"));
    }

    @Test
    void returnsRoundingTypesUsingTheCatalystResponseShape() throws Exception {

        var controller = new GetRoundingTypeListController(
            input -> new GetRoundingTypeList.Output(List.of("HALF_UP", "DOWN")),
            this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getRoundingTypeList"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0]").value("HALF_UP"))
           .andExpect(jsonPath("$[1]").value("DOWN"));
    }

    @Test
    void returnsSchemeLevelSplitParticipantRoleNamesFromConfiguration() throws Exception {

        var controller = new GetSchemeLevelSplitParticipantRoleNameListController(
            input -> new GetSchemeLevelSplitParticipantRoleNameList.Output(
                List.of("payerFeeCatalyst", "payeeFeeCatalyst", "schemeFeeCatalyst")),
            this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get(
                "/secured/catalyst/getSchemeLevelSplitParticipantRoleNameList"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0]").value("payerFeeCatalyst"))
           .andExpect(jsonPath("$[1]").value("payeeFeeCatalyst"))
           .andExpect(jsonPath("$[2]").value("schemeFeeCatalyst"));
    }

    @Test
    void returnsSchemeLevelCurrenciesInConfiguredOrder() throws Exception {

        var controller = new GetSchemeLevelCurrencyListController(
            input -> new GetSchemeLevelCurrencyList.Output(List.of("USD", "GNF")), this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getSchemeLevelCurrencyList"))
           .andExpect(status().isOk())
           .andExpect(content().json("[\"USD\",\"GNF\"]", true));
    }
}
