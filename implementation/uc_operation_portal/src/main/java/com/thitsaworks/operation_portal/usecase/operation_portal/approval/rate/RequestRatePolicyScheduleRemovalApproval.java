package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface RequestRatePolicyScheduleRemovalApproval
    extends UseCase<RequestRatePolicyScheduleRemovalApproval.Input, RequestRatePolicyScheduleRemovalApproval.Output> {

    record Input(String ratePair, Long policyScheduleId, UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
