package com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

public interface RequestScenarioCreationApproval
    extends UseCase<RequestScenarioCreationApproval.Input, RequestScenarioCreationApproval.Output> {

    record Input(String currency, String name, String description, String scenarioName, UserId requestedBy) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
