package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

import java.math.BigDecimal;
import java.time.Instant;

public interface RequestRatePolicySchedulingApproval
    extends UseCase<RequestRatePolicySchedulingApproval.Input, RequestRatePolicySchedulingApproval.Output> {

    record Input(String ratePair,
                 String ratePolicyId,
                 String ratePolicyName,
                 BigDecimal rate,
                 Instant effectiveAt,
                 UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
