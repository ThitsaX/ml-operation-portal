/*
 * Copyright (c) 2024-2026 ThitsaWorks Pte. Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.thitsaworks.operation_portal.usecase.operation_portal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.thitsaworks.operation_portal.component.common.identifier.PrincipalId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.common.type.ActionCode;
import com.thitsaworks.operation_portal.component.common.type.ApprovalTabCode;
import com.thitsaworks.operation_portal.component.common.type.FieldKey;
import com.thitsaworks.operation_portal.component.misc.annotation.ActionMetadata;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.component.misc.util.ActionCategory;
import com.thitsaworks.operation_portal.core.approval.data.ApprovalRequestData;
import com.thitsaworks.operation_portal.core.approval.query.ApprovalRequestQuery;
import com.thitsaworks.operation_portal.core.iam.cache.PrincipalCache;
import com.thitsaworks.operation_portal.core.iam.data.ActionData;
import com.thitsaworks.operation_portal.core.iam.exception.IAMException;
import com.thitsaworks.operation_portal.core.iam.query.IAMQuery;
import com.thitsaworks.operation_portal.usecase.OperationPortalUseCase;
import com.thitsaworks.operation_portal.usecase.operation_portal.GetFeeApprovalList;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyAssignmentApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessFeePolicyScheduleRemovalApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessScenarioActivationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessScenarioCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.ProcessScenarioDeactivationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyAssignmentApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestFeePolicyScheduleRemovalApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestScenarioActivationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestScenarioCreationApproval;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.RequestScenarioDeactivationApproval;
import com.thitsaworks.operation_portal.usecase.util.UserPermissionManager;
import com.thitsaworks.operation_portal.usecase.util.Utility;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class GetFeeApprovalListHandler
    extends OperationPortalUseCase<GetFeeApprovalList.Input, GetFeeApprovalList.Output>
    implements GetFeeApprovalList {

    private static final Logger LOG = LoggerFactory.getLogger(GetFeeApprovalListHandler.class);

    private static final Set<ActionCode> CREATE_APPROVAL_ACTIONS = Set.of(
        new ActionCode(RequestScenarioCreationApproval.class.getSimpleName()),
        new ActionCode(RequestScenarioActivationApproval.class.getSimpleName()),
        new ActionCode(RequestScenarioDeactivationApproval.class.getSimpleName()),
        new ActionCode(RequestFeePolicyAssignmentApproval.class.getSimpleName()),
        new ActionCode(RequestFeePolicyCreationApproval.class.getSimpleName()),
        new ActionCode(RequestFeePolicyScheduleRemovalApproval.class.getSimpleName()));

    private static final Set<ActionCode> MODIFY_APPROVAL_ACTIONS = Set.of(
        new ActionCode(ProcessScenarioCreationApproval.class.getSimpleName()),
        new ActionCode(ProcessScenarioActivationApproval.class.getSimpleName()),
        new ActionCode(ProcessScenarioDeactivationApproval.class.getSimpleName()),
        new ActionCode(ProcessFeePolicyAssignmentApproval.class.getSimpleName()),
        new ActionCode(ProcessFeePolicyCreationApproval.class.getSimpleName()),
        new ActionCode(ProcessFeePolicyScheduleRemovalApproval.class.getSimpleName()));

    private final ApprovalRequestQuery approvalRequestQuery;

    private final Utility utility;

    private final UserPermissionManager userPermissionManager;

    private final IAMQuery iamQuery;

    private final ObjectMapper objectMapper;

    public GetFeeApprovalListHandler(PrincipalCache principalCache,
                                     ActionAuthorizationManager actionAuthorizationManager,
                                     ApprovalRequestQuery approvalRequestQuery,
                                     Utility utility,
                                     UserPermissionManager userPermissionManager,
                                     IAMQuery iamQuery,
                                     ObjectMapper objectMapper) {

        super(principalCache, actionAuthorizationManager);
        this.approvalRequestQuery = approvalRequestQuery;
        this.utility = utility;
        this.userPermissionManager = userPermissionManager;
        this.iamQuery = iamQuery;
        this.objectMapper = objectMapper;
    }

    @Override
    protected Output onExecute(Input input) throws DomainException {

        var principalId = this.userPermissionManager.getCurrentUser().principalId();
        var tabCode = ApprovalTabCode.FEE.name();
        final List<ApprovalRequestData> requests;

        if (this.hasApprovalPermissions(principalId)) {
            requests = this.approvalRequestQuery.getPendingApprovalRequestsByTabCode(tabCode);
        } else {
            var userId = new UserId(principalId.getId());
            requests = this.approvalRequestQuery.getPendingApprovalRequestsByRequestedIdAndTabCode(
                userId, tabCode);
        }

        return new Output(requests.stream().map(this::toFeeApproval).toList());
    }

    private boolean hasApprovalPermissions(PrincipalId principalId) throws IAMException {

        var grantedActions = this.iamQuery
                                 .getGrantedActionListByPrincipal(principalId)
                                 .stream()
                                 .map(ActionData::actionCode)
                                 .collect(Collectors.toSet());
        boolean canCreateApprovalRequest = CREATE_APPROVAL_ACTIONS
                                               .stream()
                                               .anyMatch(grantedActions::contains);
        boolean canModifyApprovalAction = MODIFY_APPROVAL_ACTIONS
                                              .stream()
                                              .anyMatch(grantedActions::contains);

        if (canCreateApprovalRequest && canModifyApprovalAction) {
            return true;
        }

        return !canCreateApprovalRequest && canModifyApprovalAction;
    }

    private Output.FeeApproval toFeeApproval(ApprovalRequestData request) {

        var policy = this.policyInfo(request);
        var scenarioName = Objects.toString(
            fieldValue(request, FieldKey.SCENARIO_NAME_FIELD_KEY),
            Objects.toString(fieldValue(request, FieldKey.NAME_FIELD_KEY), "unknown"));
        var policyCurrency = policy.path("transactionCurrency").asText("");
        var currency = Objects.toString(
            fieldValue(request, FieldKey.CURRENCY_FIELD_KEY),
            policyCurrency.isBlank() ? "unknown" : policyCurrency);
        var policyTarget = policy.path("name").asText();
        if (policyTarget.isBlank()) {
            policyTarget = Objects.toString(
                fieldValue(request, FieldKey.FEE_POLICY_NAME_FIELD_KEY),
                fieldValue(request, FieldKey.POLICY_SCHEDULE_ID_FIELD_KEY));
        }

        return new Output.FeeApproval(
            request.getApprovalRequestId(), request.getFundInOutAction(), scenarioName, currency,
            policyTarget, this.utility.getEmail(new UserId(request.getRequestedBy().getId())),
            request.getRequestedDtm(), request.getRespondedBy() == null ? null :
                                           this.utility.getEmail(
                                               new UserId(request.getRespondedBy().getId())),
            request.getRespondedDtm(), request.getAction(), request.getRequestCategory());
    }

    private JsonNode policyInfo(ApprovalRequestData request) {

        var json = fieldValue(request, FieldKey.POLICY_INFO_FIELD_KEY);
        if (json == null || json.isBlank()) {
            return MissingNode.getInstance();
        }

        try {
            return this.objectMapper.readTree(json);
        } catch (JsonProcessingException exception) {
            LOG.warn(
                "Could not read policy information for fee approval {}",
                request.getApprovalRequestId());
            return MissingNode.getInstance();
        }
    }

    private static String fieldValue(ApprovalRequestData request, FieldKey fieldKey) {

        return request
                   .getFieldDetails()
                   .stream()
                   .filter(detail -> fieldKey.value().equals(detail.getFieldKey()))
                   .map(detail -> detail.getFieldValue())
                   .filter(value -> value != null && !value.isBlank())
                   .findFirst()
                   .orElse(null);
    }

}
