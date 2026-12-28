package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface RequestRatePolicyActivationApproval
    extends UseCase<RequestRatePolicyActivationApproval.Input, RequestRatePolicyActivationApproval.Output> {

    record Input(String ratePair, UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
