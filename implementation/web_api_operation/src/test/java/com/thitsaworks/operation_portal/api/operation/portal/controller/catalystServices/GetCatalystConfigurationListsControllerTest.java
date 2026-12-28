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
import com.thitsaworks.operation_portal.core.catalyst.api.ratepair.GetRatepairSummaries;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetCurrentRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicies;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetCurrencyList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetCurrentRatePolicy.Output;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRateApprovalList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRatepairList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRatepairSummaryList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRatePolicyList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRatePolicyScheduleList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRoundingTypeList;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetSchemeLevelSplitParticipantRoleNameList;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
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
    void returnsRatepairsUsingTheCatalystResponseShape() throws Exception {

        var controller = new GetRatepairListController(
            input -> new GetRatepairList.Output(List.of("USD/MMK", "EUR/USD")),
            this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getRatepairList"))
           .andExpect(status().isOk())
           .andExpect(content().json("[\"USD/MMK\",\"EUR/USD\"]"));
    }

    @Test
    void returnsRatepairSummariesUsingTheCatalystResponseShape() throws Exception {

        var ratePair = new GetRatepairSummaries.RatePair(
            "LRDUSD", "LRD", "USD", "true", "923157290901573632", "LRDUSD_DOWN",
            new BigDecimal("1200.32"), "1797911940", null, null, null, null);
        var controller = new GetRatepairSummaryListController(
            input -> new GetRatepairSummaryList.Output(
                new GetRatepairSummaries.Response(List.of(ratePair))),
            this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getRatepairSummaryList"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.ratePairs[0].ratePair").value("LRDUSD"))
           .andExpect(jsonPath("$.ratePairs[0].currentRate").value(1200.32))
           .andExpect(jsonPath("$.ratePairs[0].nextPolicyId").doesNotExist());
    }

    @Test
    void returnsRatePoliciesUsingTheCatalystResponseShape() throws Exception {

        var schedule = new GetRatePolicies.Schedule(
            "923160517755801600", "CURRENT", new BigDecimal("1200.32"), "1797911940");
        var ratePolicy = new GetRatePolicies.RatePolicy(
            "923157290901573632", "LRDUSD_DOWN", "LRDUSD", "DOWN", List.of(schedule));
        var controller = new GetRatePolicyListController(
            input -> new GetRatePolicyList.Output(
                new GetRatePolicies.Response(List.of(ratePolicy))), this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getRatePolicyList").param("ratePair", "LRDUSD"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.ratePolicies[0].policyId").value("923157290901573632"))
           .andExpect(jsonPath("$.ratePolicies[0].ratePair").value("LRDUSD"))
           .andExpect(jsonPath("$.ratePolicies[0].schedules[0].rate").value(1200.32));
    }

    @Test
    void returnsCurrentRatePolicyUsingTheCatalystResponseShape() throws Exception {

        var currentPolicy = new GetCurrentRatePolicy.Response(
            "923157290901573632", "LRDUSD", "true", "923157290901573632",
            "LRDUSD_DOWN", new BigDecimal("1200.32"), "DOWN", "1797911940",
            null, null, null, null);
        var controller = new GetCurrentRatePolicyController(
            input -> new Output(currentPolicy), this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getCurrentRatePolicy").param("ratePair", "LRDUSD"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.currentPolicyId").value("923157290901573632"))
           .andExpect(jsonPath("$.currentRate").value(1200.32))
           .andExpect(jsonPath("$.nextPolicyId").doesNotExist());
    }

    @Test
    void returnsRatePolicySchedulesUsingTheCatalystResponseShape() throws Exception {

        var schedule = new GetRatePolicySchedules.RatePolicySchedule(
            "923160517755801600", "LRDUSD", "923157290901573632", "LRDUSD_DOWN",
            "DOWN", new BigDecimal("1200.32"), "1797911940", "CURRENT");
        var controller = new GetRatePolicyScheduleListController(
            input -> new GetRatePolicyScheduleList.Output(
                new GetRatePolicySchedules.Response(List.of(schedule))),
            this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(
                get("/secured/catalyst/getRatePolicyScheduleList").param("ratePair", "LRDUSD"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.ratePolicySchedules[0].id").value("923160517755801600"))
           .andExpect(jsonPath("$.ratePolicySchedules[0].rate").value(1200.32))
           .andExpect(jsonPath("$.ratePolicySchedules[0].status").value("CURRENT"));
    }

    @Test
    void returnsRateApprovalsInThePendingApprovalListEnvelope() throws Exception {

        var controller = new GetRateApprovalListController(
            input -> new GetRateApprovalList.Output(List.of()), this.objectMapper);
        var mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(get("/secured/catalyst/getRateApprovalList"))
           .andExpect(status().isOk())
           .andExpect(content().json("{\"pendingApprovalList\":[]}"));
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
}
