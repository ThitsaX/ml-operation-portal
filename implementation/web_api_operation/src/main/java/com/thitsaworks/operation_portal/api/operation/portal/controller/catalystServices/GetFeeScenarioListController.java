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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenarios.Scenario;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetFeeScenarioList;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.List;

@RestController
@ConditionalOnProperty(name = "CATALYST_ENABLED", havingValue = "true")
@RequiredArgsConstructor
public class GetFeeScenarioListController {

    private static final Logger LOG = LoggerFactory.getLogger(GetFeeScenarioListController.class);

    private final GetFeeScenarioList getFeeScenarioList;

    private final ObjectMapper objectMapper;

    @GetMapping(value = "/secured/catalyst/getFeeScenarioList")
    public ResponseEntity<Response> execute(@RequestParam(
                                                value = "active",
                                                required = false) String active,
                                            @RequestParam(
                                                value = "page",
                                                required = false) Integer page,
                                            @RequestParam(
                                                value = "pageSize",
                                                required = false) Integer pageSize)
        throws DomainException, JsonProcessingException {

        LOG.info(
            "Get Fee Scenario List Request : active=[{}], page=[{}], pageSize=[{}]", active,
            page, pageSize);

        var output = this.getFeeScenarioList
                         .execute(new GetFeeScenarioList.Input(active, page, pageSize))
                         .response();
        var response = new Response(output.scenarios(), output.total(), output.totalPages());

        LOG.info(
            "Get Fee Scenario List Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("scenarios") List<Scenario> scenarios,
                           @JsonProperty("total") long total,
                           @JsonProperty("totalPages") int totalPages) { }

}
