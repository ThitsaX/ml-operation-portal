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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy.Response;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.TemplatizeFeePolicy;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetFeePolicy;
import com.thitsaworks.operation_portal.usecase.operation_portal.TemplatizeFeePolicy.Output;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TemplatizeFeePolicyControllerTest {

    @Test
    void returnsTheSamePolicyResponseWithFullSplitData() throws Exception {

        var mapper = new ObjectMapper();
        var policyJson = """
            {
              "id":"321",
              "name":"Domestic transfers",
              "transactionCurrency":"MMK",
              "formulaSet":{
                "id":"55",
                "formulas":[{
                  "id":"56",
                  "name":"Tier 1",
                  "amountGte":0,
                  "type":"FIXED",
                  "value":100,
                  "rounding":"HALF_UP",
                  "feeSplitSet":{
                    "id":"57",
                    "splits":[{
                      "id":"58",
                      "role":"HUB",
                      "type":"FIXED",
                      "value":100,
                      "isRemainderRecipient":true
                    }]
                  }
                }]
              }
            }
            """;
        var template = mapper.readValue(policyJson, TemplatizeFeePolicy.Response.class);
        var policy = mapper.readValue(policyJson, Response.class);
        var templatize = new TemplatizeFeePolicyController(input -> {
            assertEquals(321L, input.request().feePolicyId());
            return new Output(template);
        }, mapper);
        var getFeePolicy = new GetFeePolicyController(input -> new GetFeePolicy.Output(policy), mapper);

        var mvc = MockMvcBuilders.standaloneSetup(templatize, getFeePolicy).build();
        var templateResponse = mvc.perform(get("/secured/catalyst/templatizeFeePolicy")
                .param("feePolicyId", "321"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var policyResponse = mvc.perform(get("/secured/catalyst/getFeePolicy")
                .param("feePolicyId", "321"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(mapper.readTree(policyResponse), mapper.readTree(templateResponse));

        var splitSet = mapper.readTree(templateResponse).at("/formulaSet/formulas/0/feeSplitSet");
        assertEquals("57", splitSet.path("id").asText());
        assertEquals("58", splitSet.at("/splits/0/id").asText());
        assertEquals("HUB", splitSet.at("/splits/0/role").asText());
    }
}
