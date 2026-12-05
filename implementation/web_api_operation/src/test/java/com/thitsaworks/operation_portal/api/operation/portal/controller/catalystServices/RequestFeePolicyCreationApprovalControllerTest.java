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

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestFeePolicyCreationApprovalControllerTest {

    @Test
    void acceptsSeparateSplitListsForDifferentTiers() {

        assertTrue(isValid(List.of(formula(null, splits(100)), formula(null, splits(150)))));
    }

    @Test
    void acceptsMixingNewAndExistingSplitSets() {

        assertTrue(isValid(List.of(formula(null, splits(100)), formula(42L, null))));
    }

    @Test
    void rejectsMissingOrEmptySplitListWithoutExistingId() {

        assertFalse(isValid(List.of(formula(null, null))));
        assertFalse(isValid(List.of(formula(null, List.of()))));
    }

    @Test
    void rejectsFormulaWithBothExistingIdAndNewSplitList() {

        assertFalse(isValid(List.of(formula(42L, splits(100)))));
    }

    private boolean isValid(List<RequestFeePolicyCreationApprovalController.Formula> formulas) {

        var request = new RequestFeePolicyCreationApprovalController.Request(
            123L, "Domestic Transfers", "MMK",
            new RequestFeePolicyCreationApprovalController.Policy(
                "Domestic Transfer Fee", "MMK", formulas),
            "1893456000");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request).isEmpty();
        }
    }

    private List<RequestFeePolicyCreationApprovalController.Split> splits(long value) {

        return List.of(new RequestFeePolicyCreationApprovalController.Split(
            "HUB", "FIXED", BigDecimal.valueOf(value), true));
    }

    private RequestFeePolicyCreationApprovalController.Formula formula(
        Long feeSplitSetId,
        List<RequestFeePolicyCreationApprovalController.Split> splitSetInfoList) {

        return new RequestFeePolicyCreationApprovalController.Formula(
            "Tier", BigDecimal.ZERO, "FIXED", BigDecimal.ONE, "HALF_UP",
            feeSplitSetId, splitSetInfoList);
    }
}
