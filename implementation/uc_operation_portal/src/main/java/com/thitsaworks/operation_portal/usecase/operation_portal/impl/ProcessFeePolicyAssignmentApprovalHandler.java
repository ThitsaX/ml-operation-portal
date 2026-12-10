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
import com.thitsaworks.operation_portal.core.catalyst.CatalystConfiguration;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.AddPolicySchedule;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyAssignmentApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessFeePolicyAssignmentApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessFeePolicyAssignmentApproval.Input, ProcessFeePolicyAssignmentApproval.Output>
    implements ProcessFeePolicyAssignmentApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    private final boolean allowNonFutureEffectiveAt;

    public ProcessFeePolicyAssignmentApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
                                                     CreateOutputAuditCommand createOutputAuditCommand,
                                                     CreateExceptionAuditCommand createExceptionAuditCommand,
                                                     ObjectMapper objectMapper,
                                                     PrincipalCache principalCache,
                                                     ActionAuthorizationManager actionAuthorizationManager,
                                                     FeeApprovalProcessSupport feeApprovalProcessSupport,
                                                     CatalystClient catalystClient,
                                                     CatalystConfiguration.Settings catalystSettings) {

        super(
            createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
            objectMapper, principalCache, actionAuthorizationManager);
        this.feeApprovalProcessSupport = feeApprovalProcessSupport;
        this.catalystClient = catalystClient;
        this.allowNonFutureEffectiveAt = catalystSettings.allowNonFutureEffectiveAt();
    }

    @Override
    protected Output onExecute(Input input) throws DomainException, JsonProcessingException {

        var approvalRequest = this.feeApprovalProcessSupport.getApprovalRequest(
            input.approvalRequestId(), input.responseUserId(), FeeActionType.ASSIGN_FEE_POLICY);

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var scenarioId = this.feeApprovalProcessSupport.requiredLongFieldValue(
                approvalRequest, FieldKey.SCENARIO_ID_FIELD_KEY.value());
            var feePolicyId = this.feeApprovalProcessSupport.requiredLongFieldValue(
                approvalRequest, FieldKey.FEE_POLICY_ID_FIELD_KEY.value());
            var effectiveAt = this.feeApprovalProcessSupport.requiredInstantFieldValue(
                approvalRequest, FieldKey.EFFECTIVE_AT_FIELD_KEY.value());

            ProcessFeePolicyCreationApprovalHandler.validateEffectiveAt(
                effectiveAt, Instant.now(), this.allowNonFutureEffectiveAt);

            this.catalystClient.addPolicySchedule(
                new AddPolicySchedule.Request(
                    scenarioId, effectiveAt.getEpochSecond(),
                    feePolicyId));
        }

        return new Output(
            this.feeApprovalProcessSupport.executeApprovalAction(
                input.approvalRequestId(), input.action(), input.responseUserId()));
    }

}
