package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.approval.command.CreateApprovalRequestByCategoryCommand;
import com.thitsaworks.operation_portal.core.approval.command.CreateApprovalRequestFieldDetailCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.RatePolicyScheduleLookup;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.RequestRatePolicyScheduleRemovalApproval;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;


@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class RequestRatePolicyScheduleRemovalApprovalHandler
    extends OperationPortalAuditableUseCase<RequestRatePolicyScheduleRemovalApproval.Input, RequestRatePolicyScheduleRemovalApproval.Output>
    implements RequestRatePolicyScheduleRemovalApproval {

    private static final String REQUEST_CATEGORY = "RATE";

    private final RatePolicyScheduleLookup scheduleLookup;

    private final CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand;

    private final CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand;

    public RequestRatePolicyScheduleRemovalApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
                                                          CreateOutputAuditCommand createOutputAuditCommand,
                                                          CreateExceptionAuditCommand createExceptionAuditCommand,
                                                          ObjectMapper objectMapper,
                                                          PrincipalCache principalCache,
                                                          ActionAuthorizationManager actionAuthorizationManager,
                                                          CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand,
                                                          CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand,
                                                          RatePolicyScheduleLookup scheduleLookup) {

        super(
            createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
            objectMapper, principalCache, actionAuthorizationManager);
        this.scheduleLookup = scheduleLookup;
        this.createApprovalRequestByCategoryCommand = createApprovalRequestByCategoryCommand;
        this.createApprovalRequestFieldDetailCommand = createApprovalRequestFieldDetailCommand;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException {

        var schedule = this.scheduleLookup.getFutureSchedule(input.ratePair(), input.policyScheduleId());
        var output = this.createApprovalRequestByCategoryCommand.execute(
            new CreateApprovalRequestByCategoryCommand.Input(
                "REMOVE_RATE_POLICY_SCHEDULE", input.requestedBy(),
                REQUEST_CATEGORY));

        var approvalRequestId = output.approvalRequestId();
        this.createTextFieldDetail(approvalRequestId, "ratePair", input.ratePair());
        this.createTextFieldDetail(
            approvalRequestId, FieldKey.POLICY_SCHEDULE_ID_FIELD_KEY.value(),
            input.policyScheduleId().toString());
        this.createTextFieldDetail(approvalRequestId, "ratePolicyName", schedule.policyName());

        return new Output(output.approvalRequestId());
    }

    private void createTextFieldDetail(ApprovalRequestId approvalRequestId,
                                       String fieldKey,
                                       String fieldValue) {

        this.createApprovalRequestFieldDetailCommand.execute(
            new CreateApprovalRequestFieldDetailCommand.Input(
                approvalRequestId, fieldKey, null, fieldValue, null, null, "TEXT", null,
                REQUEST_CATEGORY));
    }

}
