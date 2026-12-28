package com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.common.type.ApprovalActionType;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface ProcessRatePolicyScheduleRemovalApproval
    extends UseCase<ProcessRatePolicyScheduleRemovalApproval.Input,
                       ProcessRatePolicyScheduleRemovalApproval.Output> {

    record Input(ApprovalRequestId approvalRequestId,
                 ApprovalActionType action,
                 UserId responseUserId) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
