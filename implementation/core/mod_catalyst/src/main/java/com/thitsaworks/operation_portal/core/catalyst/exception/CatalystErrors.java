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
package com.thitsaworks.operation_portal.core.catalyst.exception;

import com.thitsaworks.operation_portal.component.misc.exception.ErrorMessage;

public final class CatalystErrors {

    private CatalystErrors() { }

    public static final ErrorMessage CONNECTION_ERROR =
        new ErrorMessage("CATALYST_CONNECTION_ERROR", "Failed to connect to Catalyst.");

    public static final ErrorMessage API_ERROR =
        new ErrorMessage("CATALYST_ERROR", "Catalyst could not process the request.");

    public static final ErrorMessage FEE_DISABLED =
        new ErrorMessage("FEE_DISABLED", "Fee management is disabled.");

    public static final ErrorMessage EFFECTIVE_AT_MUST_BE_IN_FUTURE =
        new ErrorMessage("EFFECTIVE_AT_MUST_BE_IN_FUTURE",
                         "The fee policy effective time must be after the approval time.");

    public static final ErrorMessage FEE_CONFIG_NOT_FOUND = new ErrorMessage("FEE_CONFIG_NOT_FOUND", "System cannot find the fee configuration with provided ID : [{0}].");

    public static final ErrorMessage RATE_POLICY_SCHEDULE_NOT_FOUND =
        new ErrorMessage("RATE_POLICY_SCHEDULE_NOT_FOUND",
                         "No rate policy schedule matched the rate pair and schedule ID.");

    public static final ErrorMessage RATE_POLICY_SCHEDULE_NOT_FUTURE =
        new ErrorMessage("RATE_POLICY_SCHEDULE_NOT_FUTURE",
                         "Only future rate policy schedules can be removed.");

}
