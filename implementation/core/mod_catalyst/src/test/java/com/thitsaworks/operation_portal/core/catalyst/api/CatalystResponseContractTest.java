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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateAndScheduleFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetFeePolicyList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetPolicyScheduleList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenarioList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.RemovePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepair.GetRatepairSummaries;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetCurrentRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicies;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalystResponseContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void scenarioDetailReturnsBooleanActiveAndOmitsPolicySchedules() throws Exception {
        var response = this.objectMapper.readValue("""
            {"active":"false","policySchedules":[]}
            """, GetScenario.Response.class);

        var json = this.objectMapper.readTree(this.objectMapper.writeValueAsString(response));
        assertTrue(json.get("active").isBoolean());
        assertFalse(json.get("active").booleanValue());
        assertFalse(json.has("policySchedules"));
    }

    @Test
    void serializesAtomicFeePolicyCreationAndScheduleRequest() throws Exception {

        var request = new CreateAndScheduleFeePolicy.Request(
            915564747166846976L,
            1796808352L,
            "Payment Policy",
            "MMK",
            List.of(new CreateAndScheduleFeePolicy.Formula(
                "Default Tier 1",
                BigDecimal.ZERO,
                "FIXED",
                BigDecimal.ONE,
                "HALF_UP",
                null,
                List.of(new CreateAndScheduleFeePolicy.Split(
                    "PAYER_FSP", "FIXED", BigDecimal.ONE, false)))));

        var json = this.objectMapper.readTree(this.objectMapper.writeValueAsString(request));

        assertEquals(915564747166846976L, json.get("scenarioId").longValue());
        assertTrue(json.get("effectiveAt").isIntegralNumber());
        assertEquals(1796808352L, json.get("effectiveAt").longValue());
        assertTrue(json.get("formulas").get(0).get("feeSplitSetId").isNull());
        assertEquals(
            "PAYER_FSP",
            json.get("formulas").get(0).get("splits").get(0).get("role").textValue());
    }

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
    void deserializesRatepairSummariesWithNullablePolicyFields() throws Exception {

        String json = """
            {"ratePairs":[
              {"ratePair":"GNFUSD","sourceCurrency":"GNF","targetCurrency":"USD",
               "active":"true","currentPolicyId":null,"currentPolicyName":null,
               "currentRate":null,"currentEffectiveAt":null,"nextPolicyId":null,
               "nextPolicyName":null,"nextRate":null,"nextEffectiveAt":null},
              {"ratePair":"LRDUSD","sourceCurrency":"LRD","targetCurrency":"USD",
               "active":"true","currentPolicyId":"923157290901573632",
               "currentPolicyName":"LRDUSD_DOWN","currentRate":1200.32,
               "currentEffectiveAt":"1797911940","nextPolicyId":null,
               "nextPolicyName":null,"nextRate":null,"nextEffectiveAt":null}
            ]}
            """;

        GetRatepairSummaries.Response response =
            this.objectMapper.readValue(json, GetRatepairSummaries.Response.class);

        assertEquals(2, response.ratePairs().size());
        assertEquals(
            new BigDecimal("1200.32"), response.ratePairs().get(1).currentRate());
        assertEquals("923157290901573632", response.ratePairs().get(1).currentPolicyId());
        assertEquals(null, response.ratePairs().getFirst().currentRate());
    }

    @Test
    void deserializesRatePoliciesWithSchedules() throws Exception {

        String json = """
            {"ratePolicies":[{"policyId":"923157290901573632",
              "policyName":"LRDUSD_DOWN","ratePair":"LRDUSD","rounding":"DOWN",
              "schedules":[{"scheduleId":"923160517755801600","status":"CURRENT",
                "rate":1200.32,"effectiveAt":"1797911940","futureField":"ignored"}]}],
              "futureResponseField":"ignored"}
            """;

        GetRatePolicies.Response response =
            this.objectMapper.readValue(json, GetRatePolicies.Response.class);

        assertEquals("923157290901573632", response.ratePolicies().getFirst().policyId());
        assertEquals("LRDUSD", response.ratePolicies().getFirst().ratePair());
        assertEquals(
            new BigDecimal("1200.32"),
            response.ratePolicies().getFirst().schedules().getFirst().rate());
    }

    @Test
    void deserializesCurrentRatePolicyWithNullableNextPolicy() throws Exception {

        String json = """
            {"id":"923157290901573632","ratePair":"LRDUSD","active":"true",
             "currentPolicyId":"923157290901573632","currentPolicyName":"LRDUSD_DOWN",
             "currentRate":1200.32,"rounding":"DOWN","effectiveAt":"1797911940",
             "nextPolicyId":null,"nextPolicyName":null,"nextRate":null,
             "nextEffectiveAt":null,"futureResponseField":"ignored"}
            """;

        GetCurrentRatePolicy.Response response =
            this.objectMapper.readValue(json, GetCurrentRatePolicy.Response.class);

        assertEquals("923157290901573632", response.currentPolicyId());
        assertEquals(new BigDecimal("1200.32"), response.currentRate());
        assertEquals(null, response.nextPolicyId());
    }

    @Test
    void deserializesRatePolicySchedulesAndIgnoresPaginationFields() throws Exception {

        String json = """
            {"ratePolicySchedules":[{"id":"923160517755801600","ratePair":"LRDUSD",
              "ratePolicyId":"923157290901573632","policyName":"LRDUSD_DOWN",
              "rounding":"DOWN","rate":1200.32,"effectiveAt":"1797911940",
              "status":"CURRENT","futureField":"ignored"}],"total":"1","totalPages":"1"}
            """;

        GetRatePolicySchedules.Response response =
            this.objectMapper.readValue(json, GetRatePolicySchedules.Response.class);

        assertEquals("923160517755801600", response.ratePolicySchedules().getFirst().id());
        assertEquals(
            new BigDecimal("1200.32"), response.ratePolicySchedules().getFirst().rate());
        assertEquals("CURRENT", response.ratePolicySchedules().getFirst().status());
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
