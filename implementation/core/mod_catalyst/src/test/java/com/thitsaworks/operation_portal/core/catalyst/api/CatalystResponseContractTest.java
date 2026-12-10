/*
 * Copyright (c) 2024-2026 ThitsaWorks Pte. Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 */
package com.thitsaworks.operation_portal.core.catalyst.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.AddPolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetFeePolicyList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetPolicyScheduleList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenarioList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.RemovePolicySchedule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalystResponseContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void serializesPolicyScheduleStartAtAsIntegerEpochSeconds() throws Exception {

        var request = new AddPolicySchedule.Request(
            917167803440877568L, 1797379200L, 918836607883464704L);

        var json = this.objectMapper.readTree(this.objectMapper.writeValueAsString(request));

        assertTrue(json.get("startAt").isIntegralNumber());
        assertEquals(1797379200L, json.get("startAt").longValue());
    }

    @Test
    void deserializesCreatedScenarioAndIgnoresUnknownFields() throws Exception {

        String json = """
            {"scenarioId":1794904492754,"futureResponseField":"ignored"}
            """;

        CreateScenario.Response response =
            this.objectMapper.readValue(json, CreateScenario.Response.class);

        assertEquals(1794904492754L, response.scenarioId());
    }

    @Test
    void deserializesRemovedPolicyScheduleAndIgnoresUnknownFields() throws Exception {

        String json = """
            {"removed":true,"futureResponseField":"ignored"}
            """;

        RemovePolicySchedule.Response response =
            this.objectMapper.readValue(json, RemovePolicySchedule.Response.class);

        assertTrue(response.removed());
    }

    @Test
    void deserializesPaginatedScenarioResponse() throws Exception {

        String json = """
            {
              "scenarios": [{"id":"1794904492754","name":"PERSON_TO_PERSON","currency":"GNF","active":true}],
              "total": 25,
              "totalPages": 3,
              "futureResponseField": "ignored"
            }
            """;

        GetScenarioList.Response response = this.objectMapper.readValue(json, GetScenarioList.Response.class);

        assertEquals(25, response.total());
        assertEquals(3, response.totalPages());
        assertEquals("1794904492754", response.scenarios().getFirst().id());
        assertTrue(response.scenarios().getFirst().active());
    }

    @Test
    void deserializesCurrentPolicyWithCompleteFormulaAndSplitConfiguration() throws Exception {

        String json = """
            {
              "id": 1794904492756,
              "name": "P2P GNF Policy v1",
              "transactionCurrency": "GNF",
              "formulaSet": {
                "id": 1794904492757,
                "formulas": [{
                  "id": 1794904492758,
                  "name": "Tier 1",
                  "amountGte": 1,
                  "type": "FIXED",
                  "value": 1000,
                  "rounding": "DOWN",
                  "feeSplitSet": {
                    "id": 1794904492759,
                    "splits": [{
                      "id": 1794904492760,
                      "role": "HUB",
                      "type": "PERCENTAGE",
                      "value": 30,
                      "isRemainderRecipient": false
                    }]
                  }
                }]
              }
            }
            """;

        GetCurrentFeePolicy.Response response =
            this.objectMapper.readValue(json, GetCurrentFeePolicy.Response.class);

        assertEquals(1794904492756L, response.id());
        assertEquals(new BigDecimal("1000"), response.formulaSet().formulas().getFirst().value());
        assertFalse(response.formulaSet()
                            .formulas()
                            .getFirst()
                            .feeSplitSet()
                            .splits()
                            .getFirst()
                            .isRemainderRecipient());
    }

    @Test
    void deserializesScheduleStatusesAndEpochSeconds() throws Exception {

        String json = """
            {
              "policySchedules": [{
                "scenarioId":"1794904492754",
                "policyScheduleId":"1794904492755",
                "feePolicyId":"1794904492756",
                "feePolicyName":"P2P GNF Policy v1",
                "startAt":1794927386,
                "status":"PREVIOUS"
              }],
              "total":1,
              "totalPages":1
            }
            """;

        GetPolicyScheduleList.Response response =
            this.objectMapper.readValue(json, GetPolicyScheduleList.Response.class);

        assertEquals(1794927386L, response.policySchedules().getFirst().startAt());
        assertEquals(
            GetPolicyScheduleList.Status.PREVIOUS,
                     response.policySchedules().getFirst().status());
    }

    @Test
    void deserializesRawFeePolicyArray() throws Exception {

        String json = """
            [{"id":"1794904492754","name":"P2P GNF Policy v1","transactionCurrency":"GNF"}]
            """;

        List<GetFeePolicyList.Response> response = this.objectMapper.readValue(
            json, new TypeReference<>() { });

        assertEquals("GNF", response.getFirst().transactionCurrency());
    }

    @Test
    void deserializesCalculatedFeeAndIgnoresUnknownNestedFields() throws Exception {

        String json = """
            {"feeCalculationResultData":{"transactionCurrency":"GNF","transactionAmount":1000,
            "feePolicyTierName":"Tier 1","feeCurrency":"GNF","totalFeeAmount":30,
            "feeSplits":{"HUB":{"currency":"GNF","amount":30,"futureField":true}},
            "feePolicy":{"feePolicyId":1,"scenario":"PERSON_TO_PERSON","transactionCurrency":"GNF",
            "formula":[]},"futureField":"ignored"}}
            """;

        CalculateFee.Response response = this.objectMapper.readValue(json, CalculateFee.Response.class);

        assertEquals(new BigDecimal("30"), response.feeCalculationResultData().totalFeeAmount());
        assertEquals("GNF", response.feeCalculationResultData().feeSplits().get("HUB").currency());
    }
}
