package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.type.ApprovalTabCode;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.DisableRatePolicy;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicyDeactivationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessRatePolicyDeactivationApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessRatePolicyDeactivationApproval.Input,
                                               ProcessRatePolicyDeactivationApproval.Output>
    implements ProcessRatePolicyDeactivationApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessRatePolicyDeactivationApprovalHandler(
        CreateInputAuditCommand createInputAuditCommand,
        CreateOutputAuditCommand createOutputAuditCommand,
        CreateExceptionAuditCommand createExceptionAuditCommand,
        ObjectMapper objectMapper,
        PrincipalCache principalCache,
        ActionAuthorizationManager actionAuthorizationManager,
        FeeApprovalProcessSupport feeApprovalProcessSupport,
        CatalystClient catalystClient) {

        super(createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
              objectMapper, principalCache, actionAuthorizationManager);
        this.feeApprovalProcessSupport = feeApprovalProcessSupport;
        this.catalystClient = catalystClient;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException, JsonProcessingException {

        var approvalRequest = this.feeApprovalProcessSupport.getApprovalRequest(
            input.approvalRequestId(), input.responseUserId(), ApprovalTabCode.RATE,
            "DISABLE_RATE_POLICY");

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var ratePair = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "ratePair");
            this.catalystClient.disableRatePolicy(new DisableRatePolicy.Request(ratePair));
        }

        return new Output(this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(), input.responseUserId()));
    }
}
