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
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.CreateRatePolicy;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.net.ConnectException;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessRatePolicyCreationApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessRatePolicyCreationApproval.Input,
                                               ProcessRatePolicyCreationApproval.Output>
    implements ProcessRatePolicyCreationApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessRatePolicyCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
            input.approvalRequestId(), input.responseUserId(), ApprovalTabCode.RATE,
            "CREATE_RATE_POLICY");

        String ratePolicyId = null;
        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            var name = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "ratePolicyName");
            var ratePair = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "ratePair");
            var rounding = this.feeApprovalProcessSupport.requiredFieldValue(
                approvalRequest, "rounding");

            var response = this.catalystClient.createRatePolicy(
                new CreateRatePolicy.Request(name, ratePair, rounding));
            if (response == null || response.ratePolicyId() == null
                || !response.ratePolicyId().matches("[0-9]+")) {
                throw new CatalystException(
                    CatalystErrors.API_ERROR.description("Catalyst did not return a valid ratePolicyId"));
            }
            ratePolicyId = response.ratePolicyId();
        }

        this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(), input.responseUserId());
        return new Output(ratePolicyId);
    }

}
