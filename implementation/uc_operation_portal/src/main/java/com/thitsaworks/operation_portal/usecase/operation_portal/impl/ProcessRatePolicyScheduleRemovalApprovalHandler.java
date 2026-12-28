package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.type.ApprovalTabCode;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.RatePolicyScheduleLookup;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.RemoveRatePolicySchedule;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicyScheduleRemovalApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessRatePolicyScheduleRemovalApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessRatePolicyScheduleRemovalApproval.Input,
                                               ProcessRatePolicyScheduleRemovalApproval.Output>
    implements ProcessRatePolicyScheduleRemovalApproval {

    private final CatalystClient catalystClient;

    private final RatePolicyScheduleLookup scheduleLookup;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessRatePolicyScheduleRemovalApprovalHandler(
        CreateInputAuditCommand createInputAuditCommand,
        CreateOutputAuditCommand createOutputAuditCommand,
        CreateExceptionAuditCommand createExceptionAuditCommand,
        ObjectMapper objectMapper,
        PrincipalCache principalCache,
        ActionAuthorizationManager actionAuthorizationManager,
        FeeApprovalProcessSupport feeApprovalProcessSupport,
        CatalystClient catalystClient,
        RatePolicyScheduleLookup scheduleLookup) {

        super(createInputAuditCommand, createOutputAuditCommand, createExceptionAuditCommand,
              objectMapper, principalCache, actionAuthorizationManager);
        this.feeApprovalProcessSupport = feeApprovalProcessSupport;
        this.catalystClient = catalystClient;
        this.scheduleLookup = scheduleLookup;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException, JsonProcessingException {

        var approvalRequest = this.feeApprovalProcessSupport.getApprovalRequest(
            input.approvalRequestId(), input.responseUserId(), ApprovalTabCode.RATE,
            "REMOVE_RATE_POLICY_SCHEDULE");

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var ratePair = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "ratePair");
            var scheduleId = this.feeApprovalProcessSupport.requiredLongFieldValue(
                approvalRequest, FieldKey.POLICY_SCHEDULE_ID_FIELD_KEY.value());

            this.scheduleLookup.getFutureSchedule(ratePair, scheduleId);
            var response = this.catalystClient.removeRatePolicySchedule(
                new RemoveRatePolicySchedule.Request(ratePair, scheduleId));
            if (response == null || !response.removed()) {
                throw new CatalystException(CatalystErrors.API_ERROR.description(
                    "Catalyst did not confirm rate policy schedule removal."));
            }
        }

        return new Output(this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(), input.responseUserId()));
    }
}
