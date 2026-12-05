package com.thitsaworks.operation_portal.usecase.operation_portal.approval.fee;

import com.thitsaworks.operation_portal.component.common.identifier.ApprovalRequestId;
import com.thitsaworks.operation_portal.component.common.identifier.UserId;
import com.thitsaworks.operation_portal.component.misc.usecase.UseCase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface RequestFeePolicyCreationApproval
    extends UseCase<RequestFeePolicyCreationApproval.Input, RequestFeePolicyCreationApproval.Output> {

    record Input(Long scenarioId,
                 String scenarioName,
                 String currency,
                 PolicyInfo policyInfo,
                 Instant effectiveAt,
                 UserId requestedBy) { }

    record SplitInfo(String role, String type, BigDecimal value, Boolean isRemainderRecipient) { }

    record PolicyInfo(String name,
                      String transactionCurrency,
                      List<FormulaInfo> formulaInfoList) { }

    record FormulaInfo(String name,
                       BigDecimal amountGte,
                       String type,
                       BigDecimal value,
                       String rounding,
                       Long feeSplitSetId,
                       List<SplitInfo> splitSetInfoList) { }

    record Output(ApprovalRequestId approvalRequestId) { }

}
