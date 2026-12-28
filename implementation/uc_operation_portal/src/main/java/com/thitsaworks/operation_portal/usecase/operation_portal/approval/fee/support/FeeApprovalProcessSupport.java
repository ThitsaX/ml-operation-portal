package com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.common.type.ApprovalActionType;
import com.thitsaworks.operation_portal.component.common.type.ApprovalTabCode;
import com.thitsaworks.operation_portal.component.common.type.FeeActionType;
import com.thitsaworks.operation_portal.component.misc.exception.DomainException;
import com.thitsaworks.operation_portal.core.approval.command.ModifyApprovalActionCommand;
import com.thitsaworks.operation_portal.core.approval.data.ApprovalRequestData;
import com.thitsaworks.operation_portal.core.approval.data.ApprovalRequestFieldDetailData;
import com.thitsaworks.operation_portal.core.approval.exception.ApprovalErrors;
import com.thitsaworks.operation_portal.core.approval.exception.ApprovalException;
import com.thitsaworks.operation_portal.core.approval.query.ApprovalRequestQuery;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.core.iam.exception.IAMErrors;
import com.thitsaworks.operation_portal.core.iam.exception.IAMException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class FeeApprovalProcessSupport {

    private static final Logger LOG = LoggerFactory.getLogger(FeeApprovalProcessSupport.class);

    private final ObjectMapper objectMapper;

    private final ApprovalRequestQuery approvalRequestQuery;

    private final ModifyApprovalActionCommand modifyApprovalActionCommand;

    public ApprovalRequestData getApprovalRequest(ApprovalRequestId approvalRequestId,
                                                  UserId responseUserId,
                                                  FeeActionType expectedAction)
        throws DomainException, JsonProcessingException {

        return this.getApprovalRequest(
            approvalRequestId, responseUserId, ApprovalTabCode.FEE, expectedAction.name());
    }

    public ApprovalRequestData getApprovalRequest(ApprovalRequestId approvalRequestId,
                                                  UserId responseUserId,
                                                  ApprovalTabCode tabCode,
                                                  String expectedAction)
        throws DomainException, JsonProcessingException {

        LOG.info("Get pending approval request by ID: {}", approvalRequestId);

        var approvalRequestData = this.approvalRequestQuery.getPendingApprovalRequestByID(
            approvalRequestId, tabCode.name());

        LOG.info("Pending approval request: {}",
                 this.objectMapper.writeValueAsString(approvalRequestData));

        if (approvalRequestData.getRequestedBy().getId().equals(responseUserId.getId())) {
            throw new IAMException(IAMErrors.SELF_APPROVAL_NOT_ALLOWED);
        }

        var requestedAction = approvalRequestData.getFundInOutAction();
        if (!expectedAction.equals(requestedAction)) {
            throw new ApprovalException(ApprovalErrors.FEE_APPROVAL_ACTION_MISMATCH.format(
                expectedAction, requestedAction));
        }

        return approvalRequestData;
    }

    public boolean isRejected(ApprovalActionType action) throws ApprovalException {

        if (action == null || action == ApprovalActionType.PENDING) {
            throw new ApprovalException(ApprovalErrors.INVALID_APPROVAL_REQUEST);
        }

        return action == ApprovalActionType.REJECTED;
    }

    public ApprovalRequestId executeApprovalAction(ApprovalRequestId approvalRequestId,
                                                   ApprovalActionType action,
                                                   UserId responseUserId)
        throws ApprovalException {

        return this.modifyApprovalActionCommand.execute(
            new ModifyApprovalActionCommand.Input(approvalRequestId, action, responseUserId))
                                               .approvalRequestId();
    }

    public String requiredFieldValue(ApprovalRequestData approvalRequestData,
                                     String fieldKey) throws CatalystException {

        var value = this.fieldValue(approvalRequestData, fieldKey);

        if (value == null || value.isBlank()) {
            throw new CatalystException(CatalystErrors.FEE_CONFIG_NOT_FOUND.format(fieldKey));
        }

        return value;
    }

    public String fieldValue(ApprovalRequestData approvalRequestData, String fieldKey) {

        return approvalRequestData.getFieldDetails()
                                  .stream()
                                  .filter(fieldDetail -> fieldKey.equals(fieldDetail.getFieldKey()))
                                  .map(ApprovalRequestFieldDetailData::getFieldValue)
                                  .findFirst()
                                  .orElse(null);
    }

    public long requiredLongFieldValue(ApprovalRequestData approvalRequestData,
                                       String fieldKey) throws CatalystException {

        try {
            return Long.parseLong(this.requiredFieldValue(approvalRequestData, fieldKey));
        } catch (NumberFormatException exception) {
            throw new CatalystException(CatalystErrors.FEE_CONFIG_NOT_FOUND.format(fieldKey));
        }
    }

    public Instant requiredInstantFieldValue(ApprovalRequestData approvalRequestData,
                                             String fieldKey) throws CatalystException {

        return Instant.ofEpochSecond(this.requiredLongFieldValue(approvalRequestData, fieldKey));
    }

    public <T> T requiredJsonFieldValue(ApprovalRequestData approvalRequestData,
                                        String fieldKey,
                                        Class<T> valueType)
        throws CatalystException, JsonProcessingException {

        return this.objectMapper.readValue(
            this.requiredFieldValue(approvalRequestData, fieldKey), valueType);
    }

    public <T> T requiredJsonFieldValue(ApprovalRequestData approvalRequestData,
                                        String fieldKey,
                                        TypeReference<T> valueType)
        throws CatalystException, JsonProcessingException {

        return this.objectMapper.readValue(
            this.requiredFieldValue(approvalRequestData, fieldKey), valueType);
    }
}
