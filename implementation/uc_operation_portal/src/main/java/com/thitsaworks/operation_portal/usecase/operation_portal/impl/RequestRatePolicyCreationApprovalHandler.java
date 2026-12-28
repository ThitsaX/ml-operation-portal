package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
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
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.RequestRatePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;


@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class RequestRatePolicyCreationApprovalHandler
    extends OperationPortalAuditableUseCase<RequestRatePolicyCreationApproval.Input, RequestRatePolicyCreationApproval.Output>
    implements RequestRatePolicyCreationApproval {

    private static final String REQUEST_CATEGORY = "RATE";

    private final CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand;

    private final CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand;

    public RequestRatePolicyCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
    protected Output onExecute(Input input)
        throws DomainException {

        var output = this.createApprovalRequestByCategoryCommand.execute(
            new CreateApprovalRequestByCategoryCommand.Input(
                "CREATE_RATE_POLICY",
                input.requestedBy(), REQUEST_CATEGORY));

        this.createRequestDetails(output.approvalRequestId(), input);

        return new Output(output.approvalRequestId());

    }

    private void createRequestDetails(ApprovalRequestId approvalRequestId, Input input) {

        this.createFieldValueTextFieldDetail(
            approvalRequestId, "ratePolicyName", input.ratePolicyName());

        this.createFieldValueTextFieldDetail(
            approvalRequestId, "ratePair", input.ratePair());

        this.createFieldValueTextFieldDetail(
            approvalRequestId, "rounding", input.rounding());

    }

    private void createFieldValueTextFieldDetail(ApprovalRequestId approvalRequestId,
                                                 String fieldKey,
                                                 String fieldValue) {

        this.createApprovalRequestFieldDetailCommand.execute(
            new CreateApprovalRequestFieldDetailCommand.Input(
                approvalRequestId, fieldKey, null, fieldValue, null, null, "TEXT", null,
                REQUEST_CATEGORY));
    }

}
