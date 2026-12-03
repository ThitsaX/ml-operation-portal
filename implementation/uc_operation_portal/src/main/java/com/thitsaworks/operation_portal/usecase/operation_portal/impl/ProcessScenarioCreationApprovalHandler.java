package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.type.FeeActionType;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateScenario;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessScenarioCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.net.ConnectException;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessScenarioCreationApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessScenarioCreationApproval.Input,
                                               ProcessScenarioCreationApproval.Output>
    implements ProcessScenarioCreationApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessScenarioCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
                                                         CreateOutputAuditCommand createOutputAuditCommand,
                                                         CreateExceptionAuditCommand createExceptionAuditCommand,
                                                         ObjectMapper objectMapper,
                                                         PrincipalCache principalCache,
                                                         ActionAuthorizationManager actionAuthorizationManager,
                                                         FeeApprovalProcessSupport feeApprovalProcessSupport,
                                                         CatalystClient catalystClient) {

        super(
            createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
            objectMapper, principalCache, actionAuthorizationManager);
        this.feeApprovalProcessSupport = feeApprovalProcessSupport;
        this.catalystClient = catalystClient;
    }

    @Override
    protected Output onExecute(Input input)
        throws DomainException, ConnectException, JsonProcessingException {

        var approvalRequest = this.feeApprovalProcessSupport.getApprovalRequest(
            input.approvalRequestId(), input.responseUserId(), FeeActionType.CREATE_SCENARIO);

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var currency = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, FieldKey.CURRENCY_FIELD_KEY.value());
            // Older approvals stored the Catalyst name separately from the display name.
            var name = this.feeApprovalProcessSupport.fieldValue(
                approvalRequest, FieldKey.NAME_FIELD_KEY.value());
            if (name == null || name.isBlank()) {
                name = this.feeApprovalProcessSupport.requiredFieldValue(
                    approvalRequest, FieldKey.SCENARIO_NAME_FIELD_KEY.value());
            }
            var description = this.feeApprovalProcessSupport.fieldValue(
                approvalRequest, FieldKey.DESCRIPTION_FIELD_KEY.value());

            this.catalystClient.createScenario(
                new CreateScenario.Request(currency, name, description));
        }

        return new Output(this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(),
            input.responseUserId()));
    }

}
