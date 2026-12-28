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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRatePolicyScheduleList;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnProperty(name = "CATALYST_ENABLED", havingValue = "true")
@RequiredArgsConstructor
public class GetRatePolicyScheduleListController {

    private static final Logger LOG =
        LoggerFactory.getLogger(GetRatePolicyScheduleListController.class);

    private final GetRatePolicyScheduleList getRatePolicyScheduleList;
    private final ObjectMapper objectMapper;

    @GetMapping("/secured/catalyst/getRatePolicyScheduleList")
    public ResponseEntity<GetRatePolicySchedules.Response> execute(
        @RequestParam("ratePair") String ratePair)
        throws DomainException, JsonProcessingException {

        LOG.info("Get Rate Policy Schedule List Request : ratePair=[{}]", ratePair);

        var response = this.getRatePolicyScheduleList
                            .execute(new GetRatePolicyScheduleList.Input(ratePair))
                            .response();

        LOG.info(
            "Get Rate Policy Schedule List Response : [{}]",
            this.objectMapper.writeValueAsString(response));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
