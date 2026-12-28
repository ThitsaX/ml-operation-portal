package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RatePolicyScheduleLookup {

    private final CatalystClient catalystClient;

    public GetRatePolicySchedules.RatePolicySchedule getFutureSchedule(String ratePair, Long policyScheduleId)
        throws CatalystException {

        var response = this.catalystClient.getRatePolicySchedules(
            new GetRatePolicySchedules.Request(ratePair));
        if (response == null) {
            throw new CatalystException(CatalystErrors.API_ERROR);
        }

        var scheduleId = policyScheduleId.toString();
        var schedule = response.ratePolicySchedules().stream()
                               .filter(row -> scheduleId.equals(row.id())
                                   && ratePair.equals(row.ratePair()))
                               .findFirst()
                               .orElseThrow(() -> new CatalystException(
                                   CatalystErrors.RATE_POLICY_SCHEDULE_NOT_FOUND));

        final Instant effectiveAt;
        try {
            effectiveAt = Instant.ofEpochSecond(Long.parseLong(schedule.effectiveAt()));
        } catch (NumberFormatException | DateTimeException exception) {
            throw new CatalystException(CatalystErrors.API_ERROR.description(
                "Catalyst returned an invalid rate policy schedule effectiveAt."));
        }

        if (!effectiveAt.isAfter(Instant.now())) {
            throw new CatalystException(CatalystErrors.RATE_POLICY_SCHEDULE_NOT_FUTURE);
        }

        return schedule;
    }
}
