package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.type.FeeActionType;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.approval.data.ApprovalRequestData;
import com.thitsaworks.operation_portal.core.audit.command.CreateExceptionAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateInputAuditCommand;
import com.thitsaworks.operation_portal.core.audit.command.CreateOutputAuditCommand;
import com.thitsaworks.operation_portal.core.catalyst.CatalystClient;
import com.thitsaworks.operation_portal.core.catalyst.CatalystConfiguration;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateAndScheduleFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.PolicyInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessFeePolicyCreationApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessFeePolicyCreationApproval.Input, ProcessFeePolicyCreationApproval.Output>
    implements ProcessFeePolicyCreationApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    private final boolean allowNonFutureEffectiveAt;

    public ProcessFeePolicyCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
            input.approvalRequestId(), input.responseUserId(), FeeActionType.CREATE_FEE_POLICY);

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            this.createAndScheduleFeePolicy(approvalRequest);
        }

        return new Output(
            this.feeApprovalProcessSupport.executeApprovalAction(
                input.approvalRequestId(), input.action(), input.responseUserId()));
    }

    private void createAndScheduleFeePolicy(ApprovalRequestData approvalRequest)
        throws DomainException, JsonProcessingException {

        PolicyInfo policyInfo = this.feeApprovalProcessSupport.requiredJsonFieldValue(
            approvalRequest, FieldKey.POLICY_INFO_FIELD_KEY.value(), PolicyInfo.class);
        var scenarioId = this.feeApprovalProcessSupport.requiredLongFieldValue(
            approvalRequest, FieldKey.SCENARIO_ID_FIELD_KEY.value());
        var effectiveAt = this.feeApprovalProcessSupport.requiredInstantFieldValue(
            approvalRequest, FieldKey.EFFECTIVE_AT_FIELD_KEY.value());

        validateEffectiveAt(effectiveAt, Instant.now(), this.allowNonFutureEffectiveAt);

        var formulas = new ArrayList<CreateAndScheduleFeePolicy.Formula>();

        for (var formula : policyInfo.formulaInfoList()) {

            if (formula.splitSetInfoList() == null && formula.feeSplitSetId() == null) {
                throw new CatalystException(
                    CatalystErrors.FEE_CONFIG_NOT_FOUND.format(formula.name()));
            }

            var splits = formula.splitSetInfoList() == null ? null : formula
                                                                         .splitSetInfoList()
                                                                         .stream()
                                                                         .map(
                                                                             split -> new CreateAndScheduleFeePolicy.Split(
                                                                                 split.role(),
                                                                                 split.type(),
                                                                                 split.value(),
                                                                                 split.isRemainderRecipient()))
                                                                         .toList();

            formulas.add(new CreateAndScheduleFeePolicy.Formula(
                formula.name(), formula.amountGte(), formula.type(), formula.value(),
                formula.rounding(),
                formula.splitSetInfoList() == null ? formula.feeSplitSetId() : null, splits));
        }

        this.catalystClient.createAndScheduleFeePolicy(new CreateAndScheduleFeePolicy.Request(
            scenarioId, effectiveAt.getEpochSecond(), policyInfo.name(),
            policyInfo.transactionCurrency(), formulas));
    }

    static void validateEffectiveAt(Instant effectiveAt,
                                    Instant approvalTime,
                                    boolean allowNonFutureEffectiveAt) throws CatalystException {

        if (!allowNonFutureEffectiveAt && !effectiveAt.isAfter(approvalTime)) {
            throw new CatalystException(CatalystErrors.EFFECTIVE_AT_MUST_BE_IN_FUTURE);
        }
    }

}
