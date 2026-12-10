package com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface RequestFeePolicyScheduleRemovalApproval
    extends UseCase<RequestFeePolicyScheduleRemovalApproval.Input, RequestFeePolicyScheduleRemovalApproval.Output> {

    record Input(Long scenarioId,
                 String scenarioName,
                 String currency,
                 Long policyScheduleId,
                 String feePolicyName,
                 UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
