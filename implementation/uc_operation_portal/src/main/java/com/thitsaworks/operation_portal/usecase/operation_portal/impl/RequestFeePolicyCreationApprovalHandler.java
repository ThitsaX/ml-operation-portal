package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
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
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class RequestFeePolicyCreationApprovalHandler
    extends OperationPortalAuditableUseCase<RequestFeePolicyCreationApproval.Input, RequestFeePolicyCreationApproval.Output>
    implements RequestFeePolicyCreationApproval {

    private static final String REQUEST_CATEGORY = "FEE";

    private final ObjectMapper objectMapper;

    private final CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand;

    private final CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand;

    public RequestFeePolicyCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
        this.objectMapper = objectMapper;
        this.createApprovalRequestByCategoryCommand = createApprovalRequestByCategoryCommand;
        this.createApprovalRequestFieldDetailCommand = createApprovalRequestFieldDetailCommand;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException, JsonProcessingException {

        var output = this.createApprovalRequestByCategoryCommand.execute(
            new CreateApprovalRequestByCategoryCommand.Input(
                FeeActionType.ASSIGN_FEE_POLICY.name(),
                input.requestedBy(), REQUEST_CATEGORY));

        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.SCENARIO_ID_FIELD_KEY.value(),
            input.scenarioId() == null ? null : input.scenarioId().toString());
        this.createTextFieldDetail(
            output.approvalRequestId(), FieldKey.SCENARIO_NAME_FIELD_KEY.value(), input.scenarioName());
        this.createTextFieldDetail(
            output.approvalRequestId(), FieldKey.CURRENCY_FIELD_KEY.value(), input.currency());
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.SPLIT_INFO_LIST_FIELD_KEY.value(),
            this.objectMapper.writeValueAsString(input.splitInfoList()));
        this.createTextFieldDetail(
            output.approvalRequestId(),
            FieldKey.POLICY_INFO_FIELD_KEY.value(),
            this.objectMapper.writeValueAsString(input.policyInfo()));
        this.createTextFieldDetail(
            output.approvalRequestId(), FieldKey.EFFECTIVE_AT_FIELD_KEY.value(),
            input.effectiveAt() == null ? null :
                Long.toString(input.effectiveAt().getEpochSecond()));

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
