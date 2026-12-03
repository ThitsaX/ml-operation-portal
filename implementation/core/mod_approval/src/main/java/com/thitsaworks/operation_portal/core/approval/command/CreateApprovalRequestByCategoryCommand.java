package com.thitsaworks.operation_portal.core.approval.command;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;

public interface CreateApprovalRequestByCategoryCommand {
    Output execute(Input input);

    record Input(String requestedAction,
                 UserId requestedBy,
                 String requestCategory) { }

    record Output(ApprovalRequestId approvalRequestId) { }
}
