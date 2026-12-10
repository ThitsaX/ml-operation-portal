package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.type.FeeActionType;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.approval.command.CreateApprovalRequestByCategoryCommand;
import com.thitsaworks.operation_portal.core.approval.command.CreateApprovalRequestFieldDetailCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyAssignmentApproval;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class RequestFeePolicyAssignmentApprovalHandler
    extends OperationPortalAuditableUseCase<RequestFeePolicyAssignmentApproval.Input, RequestFeePolicyAssignmentApproval.Output>
    implements RequestFeePolicyAssignmentApproval {

    private static final String REQUEST_CATEGORY = "FEE";

    private final CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand;

    private final CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand;

    public RequestFeePolicyAssignmentApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
                                                     CreateOutputAuditCommand createOutputAuditCommand,
                                                     CreateExceptionAuditCommand createExceptionAuditCommand,
                                                     ObjectMapper objectMapper,
                                                     PrincipalCache principalCache,
                                                     ActionAuthorizationManager actionAuthorizationManager,
                                                     CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand,
                                                     CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand) {

        super(
            createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
            objectMapper, principalCache, actionAuthorizationManager);
        this.createApprovalRequestByCategoryCommand = createApprovalRequestByCategoryCommand;
        this.createApprovalRequestFieldDetailCommand = createApprovalRequestFieldDetailCommand;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException {

        var output = this.createApprovalRequestByCategoryCommand.execute(
            new CreateApprovalRequestByCategoryCommand.Input(
                FeeActionType.ASSIGN_FEE_POLICY.name(),
                input.requestedBy(), REQUEST_CATEGORY));

        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.SCENARIO_ID_FIELD_KEY.value(), input.scenarioId());
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.SCENARIO_NAME_FIELD_KEY.value(), input.scenarioName());
        this.createTextFieldDetail(
            output.approvalRequestId(), FieldKey.CURRENCY_FIELD_KEY.value(),
            input.currency());
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.FEE_POLICY_ID_FIELD_KEY.value(), input.feePolicyId());
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.FEE_POLICY_NAME_FIELD_KEY.value(), input.feePolicyName());
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.EFFECTIVE_AT_FIELD_KEY.value(),
            input.effectiveAt() == null ? null : input.effectiveAt().getEpochSecond());

        return new Output(output.approvalRequestId());
    }

    private void createTextFieldDetail(ApprovalRequestId approvalRequestId,
                                       String fieldKey,
                                       Object fieldValue) {

        this.createApprovalRequestFieldDetailCommand.execute(
            new CreateApprovalRequestFieldDetailCommand.Input(
                approvalRequestId, fieldKey, null,
                fieldValue == null ? null : fieldValue.toString(), null, null, "TEXT", null,
                REQUEST_CATEGORY));
    }

}
