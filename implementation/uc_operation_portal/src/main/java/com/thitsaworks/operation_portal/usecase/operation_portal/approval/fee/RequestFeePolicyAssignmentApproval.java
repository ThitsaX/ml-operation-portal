package com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

import java.time.Instant;

public interface RequestFeePolicyAssignmentApproval
    extends UseCase<RequestFeePolicyAssignmentApproval.Input, RequestFeePolicyAssignmentApproval.Output> {

    record Input(Long scenarioId,
                 String scenarioName,
                 String currency,
                 Long feePolicyId,
                 String feePolicyName,
                 Instant effectiveAt,
                 UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
