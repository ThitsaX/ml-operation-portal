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
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestScenarioCreationApproval;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.ConnectException;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class RequestScenarioCreationApprovalHandler
    extends OperationPortalAuditableUseCase<RequestScenarioCreationApproval.Input, RequestScenarioCreationApproval.Output>
    implements RequestScenarioCreationApproval {

    private static final Logger LOG = LoggerFactory.getLogger(
        RequestScenarioCreationApprovalHandler.class);

    private static final String REQUEST_CATEGORY = "FEE";

    private final CreateApprovalRequestByCategoryCommand createApprovalRequestByCategoryCommand;

    private final CreateApprovalRequestFieldDetailCommand createApprovalRequestFieldDetailCommand;

    public RequestScenarioCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
        throws DomainException, ConnectException, JsonProcessingException {

        var output = this.createApprovalRequestByCategoryCommand.execute(
            new CreateApprovalRequestByCategoryCommand.Input(
                FeeActionType.CREATE_SCENARIO.name(),
                input.requestedBy(), REQUEST_CATEGORY));

        this.createRequestDetails(output.approvalRequestId(), input);

        return new Output(output.approvalRequestId());

    }

    private void createRequestDetails(ApprovalRequestId approvalRequestId, Input input)
        throws DomainException, JsonProcessingException {

        this.createFieldValueTextFieldDetail(
            approvalRequestId, FieldKey.CURRENCY_FIELD_KEY.value(), input.currency());

        this.createFieldValueTextFieldDetail(
            approvalRequestId, FieldKey.NAME_FIELD_KEY.value(), input.name());

        this.createFieldValueTextFieldDetail(
            approvalRequestId, FieldKey.SCENARIO_NAME_FIELD_KEY.value(), input.scenarioName());

        this.createFieldValueTextFieldDetail(
            approvalRequestId, FieldKey.DESCRIPTION_FIELD_KEY.value(), input.description());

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
