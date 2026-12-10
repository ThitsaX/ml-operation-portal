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

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestFeePolicyScheduleRemovalApprovalControllerTest {

    @Test
    void requiresFeePolicyName() {

        assertTrue(isValid(new RequestFeePolicyScheduleRemovalApprovalController.Request(
            123L, "Domestic Transfers", "MMK", 456L, "Domestic Transfer Fee")));
        assertFalse(isValid(new RequestFeePolicyScheduleRemovalApprovalController.Request(
            123L, "Domestic Transfers", "MMK", 456L, " ")));
    }

    private boolean isValid(RequestFeePolicyScheduleRemovalApprovalController.Request request) {

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request).isEmpty();
        }
    }

}
