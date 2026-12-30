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
package com.thitsaworks.operation_portal.api.operation.portal.controller.coreServices;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetAuditDetailById;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GetAuditDetailByIdControllerTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void quotesOnlyNumericIdsInNestedAuditData() {
        String json = """
            {"scenarioId":9223372036854775807, "items":[{"id":1,"scenarioID":2,"user_id":3}],
             "roleIds":[4,"005",null], "amount":1.2300, "paid":0, "count":5}
            """;
        assertEquals("""
            {"scenarioId":"9223372036854775807", "items":[{"id":"1","scenarioID":"2","user_id":"3"}],
             "roleIds":["4","005",null], "amount":1.2300, "paid":0, "count":5}
            """, AuditJson.stringifyIds(mapper, json));
    }

    @Test
    void preservesMissingTextAndIncompleteEntries() {
        assertNull(AuditJson.stringifyIds(mapper, null));
        assertEquals("failure", AuditJson.stringifyIds(mapper, "failure"));
        String incomplete = "{\"id\":42,";
        assertEquals(incomplete, AuditJson.stringifyIds(mapper, incomplete));
    }

    @Test
    void reusesOriginalTextWhenNoConversionIsNeeded() {
        String json = """
            {"id":"001","userId":null,"paid":1,"valid":0,"amount":1234567890.123456789}
            """;
        assertSame(json, AuditJson.stringifyIds(mapper, json));
    }

    @Test
    void handlesUppercaseIdArraysAndPreservesEmbeddedText() {
        String json = "  [{\"USER_IDS\":[-1,2],\"message\":\"id: 42\"}]";
        assertEquals(json.replace("[-1,2]", "[\"-1\",\"2\"]"), AuditJson.stringifyIds(mapper, json));
    }

    @Test
    void convertsStoredAuditDetailsWithoutChangingTheResponseShape() throws Exception {
        GetAuditDetailById query = input -> new GetAuditDetailById.Output(
            input.auditId(), "{\"scenarioId\":12}", "{\"userId\":34}", "{\"traceId\":56}");
        var controller = new GetAuditDetailByIdController(query, mapper);

        assertEquals(new GetAuditDetailByIdController.Response(
            "7", "{\"scenarioId\":\"12\"}", "{\"userId\":\"34\"}", "{\"traceId\":\"56\"}"),
            controller.execute("7").getBody());
    }
}
