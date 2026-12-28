package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.type.ApprovalTabCode;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.AddRatePolicySchedule;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicySchedulingApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessRatePolicySchedulingApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessRatePolicySchedulingApproval.Input,
                                               ProcessRatePolicySchedulingApproval.Output>
    implements ProcessRatePolicySchedulingApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessRatePolicySchedulingApprovalHandler(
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
            "SCHEDULE_RATE_POLICY");

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var ratePolicyId = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "ratePolicyId");
            var rate = this.feeApprovalProcessSupport.requiredFieldValue(approvalRequest, "rate");
            var effectiveAt = this.feeApprovalProcessSupport.requiredInstantFieldValue(
                approvalRequest, FieldKey.EFFECTIVE_AT_FIELD_KEY.value());

            if (!effectiveAt.isAfter(Instant.now())) {
                throw new CatalystException(CatalystErrors.EFFECTIVE_AT_MUST_BE_IN_FUTURE);
            }

            this.catalystClient.addRatePolicySchedule(new AddRatePolicySchedule.Request(
                new BigDecimal(rate), ratePolicyId, Long.toString(effectiveAt.getEpochSecond())));
        }

        return new Output(this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(), input.responseUserId()));
    }
}
