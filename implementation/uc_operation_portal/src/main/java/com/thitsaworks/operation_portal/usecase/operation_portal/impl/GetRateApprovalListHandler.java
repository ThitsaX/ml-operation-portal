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
import com.thitsaworks.operation_portal.usecase.operation_portal.GetRateApprovalList;
import com.thitsaworks.operation_portal.usecase.operation_portal.approval.rate.ProcessRatePolicyCreationApproval;
import com.thitsaworks.operation_portal.usecase.util.UserPermissionManager;
import com.thitsaworks.operation_portal.usecase.util.Utility;
import com.thitsaworks.operation_portal.usecase.util.action.ActionAuthorizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@ActionMetadata(category = ActionCategory.APPROVAL_WORKFLOW)
public class GetRateApprovalListHandler
    extends OperationPortalUseCase<GetRateApprovalList.Input, GetRateApprovalList.Output>
    implements GetRateApprovalList {

    private static final Logger LOG = LoggerFactory.getLogger(GetRateApprovalListHandler.class);

    private static final ActionCode PROCESS_RATE_POLICY_CREATION =
        new ActionCode(ProcessRatePolicyCreationApproval.class.getSimpleName());


    private final ApprovalRequestQuery approvalRequestQuery;
    private final Utility utility;
    private final UserPermissionManager userPermissionManager;
    private final IAMQuery iamQuery;
    private final ObjectMapper objectMapper;

    public GetRateApprovalListHandler(PrincipalCache principalCache,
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
        var tabCode = ApprovalTabCode.RATE.name();
        final List<ApprovalRequestData> requests;

        if (this.hasApprovalPermissions(principalId)) {
            requests = this.approvalRequestQuery.getPendingApprovalRequestsByTabCode(tabCode);
        } else {
            requests = this.approvalRequestQuery.getPendingApprovalRequestsByRequestedIdAndTabCode(
                new UserId(principalId.getId()), tabCode);
        }

        return new Output(requests.stream().map(this::toApproval).toList());
    }

    private boolean hasApprovalPermissions(PrincipalId principalId) throws IAMException {

        return this.iamQuery.getGrantedActionListByPrincipal(principalId)
                            .stream()
                            .map(ActionData::actionCode)
                            .anyMatch(PROCESS_RATE_POLICY_CREATION::equals);
    }

    private Output.RateApproval toApproval(ApprovalRequestData request) {

        var policy = this.policyInfo(request);
        var ratePair = Objects.toString(
            fieldValue(request, "ratePair"), policy.path("ratePair").asText("unknown"));
        var policyTarget = policy.path("name").asText();
        if (policyTarget.isBlank()) {
            policyTarget = Objects.toString(
                fieldValue(request, "ratePolicyName"),
                fieldValue(request, FieldKey.POLICY_SCHEDULE_ID_FIELD_KEY.value()));
        }

        return new Output.RateApproval(
            request.getApprovalRequestId(), request.getFundInOutAction(), ratePair,
            policyTarget, this.utility.getEmail(new UserId(request.getRequestedBy().getId())),
            request.getRequestedDtm(), request.getRespondedBy() == null ? null :
                                           this.utility.getEmail(
                                               new UserId(request.getRespondedBy().getId())),
            request.getRespondedDtm(), request.getAction(), request.getRequestCategory());
    }

    private JsonNode policyInfo(ApprovalRequestData request) {

        var json = fieldValue(request, FieldKey.POLICY_INFO_FIELD_KEY.value());
        if (json == null || json.isBlank()) {
            return MissingNode.getInstance();
        }
        try {
            return this.objectMapper.readTree(json);
        } catch (JsonProcessingException exception) {
            LOG.warn(
                "Could not read policy information for rate approval {}",
                request.getApprovalRequestId());
            return MissingNode.getInstance();
        }
    }

    private static String fieldValue(ApprovalRequestData request, String fieldKey) {
        return request
                   .getFieldDetails()
                   .stream()
                   .filter(detail -> fieldKey.equals(detail.getFieldKey()))
                   .map(detail -> detail.getFieldValue())
                   .filter(value -> value != null && !value.isBlank())
                   .findFirst()
                   .orElse(null);
    }
}
