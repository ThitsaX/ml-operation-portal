package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface RequestRatePolicyCreationApproval
    extends UseCase<RequestRatePolicyCreationApproval.Input, RequestRatePolicyCreationApproval.Output> {

    record Input(String ratePolicyName, String ratePair, String rounding, UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
