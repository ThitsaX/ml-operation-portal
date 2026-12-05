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
package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProcessFeePolicyEffectiveTimeTest {

    @ParameterizedTest
    @CsvSource({
        "false, -1, false",
        "false, 0, false",
        "false, 1, true",
        "true, -1, true",
        "true, 0, true",
        "true, 1, true"
    })
    void validatesEffectiveTimeAtApproval(boolean allowNonFuture, long offsetSeconds,
                                          boolean shouldApprove) {

        var approvalTime = Instant.parse("2026-12-05T12:00:00Z");
        var effectiveAt = approvalTime.plusSeconds(offsetSeconds);

        if (shouldApprove) {
            assertDoesNotThrow(() -> ProcessFeePolicyCreationApprovalHandler.validateEffectiveAt(
                effectiveAt, approvalTime, allowNonFuture));
        } else {
            var exception = assertThrows(CatalystException.class,
                () -> ProcessFeePolicyCreationApprovalHandler.validateEffectiveAt(
                    effectiveAt, approvalTime, allowNonFuture));
            assertEquals(CatalystErrors.EFFECTIVE_AT_MUST_BE_IN_FUTURE, exception.getErrorMessage());
        }
    }
}
