package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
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
import com.thitsaworks.operation_portal.core.catalyst.api.fee.AddPolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateFeeSplitSet;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.usecase.OperationPortalAuditableUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.FormulaInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.PolicyInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval.SplitInfo;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support.FeeApprovalProcessSupport;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class ProcessFeePolicyCreationApprovalHandler
    extends OperationPortalAuditableUseCase<ProcessFeePolicyCreationApproval.Input,
                                               ProcessFeePolicyCreationApproval.Output>
    implements ProcessFeePolicyCreationApproval {

    private final CatalystClient catalystClient;

    private final FeeApprovalProcessSupport feeApprovalProcessSupport;

    public ProcessFeePolicyCreationApprovalHandler(CreateInputAuditCommand createInputAuditCommand,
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
    protected Output onExecute(Input input) throws DomainException, JsonProcessingException {

        var approvalRequest = this.feeApprovalProcessSupport.getApprovalRequest(
            input.approvalRequestId(), input.responseUserId(), FeeActionType.ASSIGN_FEE_POLICY);

        if (!this.feeApprovalProcessSupport.isRejected(input.action())) {
            this.createAndScheduleFeePolicy(approvalRequest);
        }

        return new Output(this.feeApprovalProcessSupport.executeApprovalAction(
            input.approvalRequestId(), input.action(),
            input.responseUserId()));
    }

    private void createAndScheduleFeePolicy(ApprovalRequestData approvalRequest)
        throws DomainException, JsonProcessingException {

        List<SplitInfo> splitInfoList = this.feeApprovalProcessSupport.requiredJsonFieldValue(
            approvalRequest, FieldKey.SPLIT_INFO_LIST_FIELD_KEY.value(), new TypeReference<>() { });
        PolicyInfo policyInfo = this.feeApprovalProcessSupport.requiredJsonFieldValue(
            approvalRequest, FieldKey.POLICY_INFO_FIELD_KEY.value(), PolicyInfo.class);
        var scenarioId = this.feeApprovalProcessSupport.requiredLongFieldValue(
            approvalRequest, FieldKey.SCENARIO_ID_FIELD_KEY.value());
        var effectiveAt = this.feeApprovalProcessSupport.requiredInstantFieldValue(
            approvalRequest, FieldKey.EFFECTIVE_AT_FIELD_KEY.value());

        var splitSet = this.catalystClient.createFeeSplitSet(
            new CreateFeeSplitSet.Request(splitInfoList.stream().map(this::toSplit).toList()));

        var feePolicy = this.catalystClient.createFeePolicy(new CreateFeePolicy.Request(
            policyInfo.name(), policyInfo.transactionCurrency(), policyInfo
                                                                     .formulaInfoList()
                                                                     .stream()
                                                                     .map(formula -> this.toFormula(
                                                                         formula,
                                                                         splitSet.feeSplitSetId()))
                                                                     .toList()));

        this.catalystClient.addPolicySchedule(
            new AddPolicySchedule.Request(scenarioId, effectiveAt, feePolicy.feePolicyId()));
    }

    private CreateFeeSplitSet.Split toSplit(SplitInfo splitInfo) {

        return new CreateFeeSplitSet.Split(
            splitInfo.role(), splitInfo.type(), splitInfo.value(),
            splitInfo.isRemainderRecipient());
    }

    private CreateFeePolicy.Formula toFormula(FormulaInfo formulaInfo, Long createdFeeSplitSetId) {

        return new CreateFeePolicy.Formula(
            formulaInfo.name(), formulaInfo.amountGte(), formulaInfo.type(), formulaInfo.value(),
            formulaInfo.rounding(), formulaInfo.feeSplitSetId() == null ? createdFeeSplitSetId :
                                        formulaInfo.feeSplitSetId());
    }

}
