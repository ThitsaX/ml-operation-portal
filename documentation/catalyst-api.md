# Catalyst API integration

The operation portal proxies Catalyst Admin and Catalyst Fee APIs through authenticated endpoints.

## Postman collections

- [Catalyst GET APIs](vault/CatalystGetApis.postman_collection.json) includes the read endpoints, query parameters, and example responses.
- [Catalyst Fee Approvals](vault/CatalystFeeApprovals.postman_collection.json) includes approval request and process endpoints, with example request and response JSON.

Import both JSON files into Postman. Set `baseUrl` to the Operation Portal API URL without a trailing slash. Set `requesterAccessKey` and `requesterSecretKey` in your local Postman environment. For approval decisions, also set `approverAccessKey` and `approverSecretKey` for a separate authorized user. The collections use these values to sign requests.

For the GET collection, set `scenarioId` for current policy and schedule lookups. Optional filters and pagination parameters can be enabled in **Params**.

For the approval collection, send a request before its matching process call. Postman saves the returned `approvalRequestId` as a string. Set `approvalAction` to `APPROVED` or `REJECTED` before sending the process call.

## Direct portal endpoints

| Operation portal endpoint | Catalyst service | Upstream endpoint |
| --- | --- | --- |
| `GET /secured/catalyst/getCurrencyList` | Admin | `GET /scenarios/currencies` |
| `GET /secured/catalyst/getRoundingTypeList` | Admin | `GET /rounding-types` |
| `GET /secured/catalyst/getFeeScenarioList?active={active}&page={page}&pageSize={pageSize}` | Admin | `GET /scenarios` |
| `GET /secured/catalyst/getCurrentFeePolicy?scenarioId={scenarioId}` | Admin | `GET /scenarios/get-current-fee-policy` |
| `GET /secured/catalyst/getFeePolicyScheduleList?scenarioId={scenarioId}&page={page}&pageSize={pageSize}` | Admin | `GET /scenarios/get-schedules` |
| `GET /secured/catalyst/getFeePolicyList?currency={currency}` | Admin | `GET /fee-policies` |
| `GET /secured/catalyst/getFeePolicy?feePolicyId={feePolicyId}` | Admin | `GET /fee-policies/{policyId}` |
| `GET /secured/catalyst/templatizeFeePolicy?feePolicyId={feePolicyId}` | Admin | `POST /fee-policies/templatize` |
| `POST /secured/catalyst/calculateFee` | Fee | `POST /fees/calculate` |
| `POST /secured/catalyst/calculateFeeWithPolicy` | Fee | `POST /fees/calculate-with-policy` |

Templatizing takes the `feePolicyId` query parameter and returns the same shape as `getFeePolicy`, including each formula's full `feeSplitSet` and its `splits`. This requires the updated Catalyst templatize response. Calculating with a specific policy takes `{"amount":10000,"feePolicyId":"321"}`. Both are direct calls.

In the GET routes, `active`, `currency`, `page`, and `pageSize` are optional. `scenarioId` is required for the current policy and schedule list.

## Approval endpoints

`GET /secured/catalyst/getFeeApprovalList` lists visible fee approvals across all statuses, newest first. It requires the `GetFeeApprovalList` permission and accepts no query parameters. Users with any fee approval process permission see the full fee approval list. Other users see only their own requests.

The response uses the `pendingApprovalList` envelope from `GetPendingApprovalList`. Each row has a string `approvalRequestId`, epoch-second timestamps, and flat `scenario`, `currency`, `policyTarget`, and `applicationStatus` fields. Schedule removal uses the saved fee policy name as its target and falls back to the schedule ID for older approvals. The list reads scenario names and currencies from the saved approvals. Missing values are returned as `"unknown"`.

Each route in the table uses `POST` and the prefix `/secured/catalyst/`. A request creates a pending approval. Processing an approval with `APPROVED` triggers the corresponding Catalyst operation.

All request routes require nonblank `scenarioName` and `currency` fields. The portal saves both and returns them as `scenario` and `currency` in the approval list. For scenario creation, Catalyst uses `scenarioName` as the name of the new scenario. For fee policy creation, `policyInfo.transactionCurrency` remains the transaction currency of the policy.

| Operation | Request route | Process route |
| --- | --- | --- |
| Scenario creation | `requestScenarioCreationApproval` | `processScenarioCreationApproval` |
| Scenario activation | `requestScenarioActivationApproval` | `processScenarioActivationApproval` |
| Scenario deactivation | `requestScenarioDeactivationApproval` | `processScenarioDeactivationApproval` |
| Fee policy creation and scheduling | `requestFeePolicyCreationApproval` | `processFeePolicyCreationApproval` |
| Existing fee policy assignment | `requestFeePolicyAssignmentApproval` | `processFeePolicyAssignmentApproval` |
| Fee policy schedule removal | `requestFeePolicyScheduleRemovalApproval` | `processFeePolicyScheduleRemovalApproval` |

Existing fee policy assignment accepts `scenarioId`, `scenarioName`, `currency`, `feePolicyId`,
`feePolicyName`, and the epoch-second `effectiveAt`. Approval creates a schedule using the existing
fee policy ID; it does not create a new fee policy.

### Fee policy split sets

Place `splitSetInfoList` inside each tier in `policyInfo.formulaInfoList`. Each list defines one split set. On approval, the portal creates a Catalyst split set for each tier that includes a list and uses the returned ID for that tier.

```json
{
  "scenarioId": 123,
  "scenarioName": "Domestic Transfers",
  "currency": "MMK",
  "policyInfo": {
    "name": "Domestic Transfer Fee",
    "transactionCurrency": "MMK",
    "formulaInfoList": [
      {
        "name": "Tier 1",
        "amountGte": 0,
        "type": "FIXED",
        "value": 100,
        "rounding": "HALF_UP",
        "splitSetInfoList": [
          {
            "role": "HUB",
            "type": "FIXED",
            "value": 100,
            "isRemainderRecipient": true
          }
        ]
      },
      {
        "name": "Tier 2",
        "amountGte": 10000,
        "type": "FIXED",
        "value": 150,
        "rounding": "HALF_UP",
        "splitSetInfoList": [
          {
            "role": "HUB",
            "type": "FIXED",
            "value": 150,
            "isRemainderRecipient": true
          }
        ]
      }
    ]
  },
  "effectiveAt": "1893456000"
}
```

Each tier supplies either a nonempty `splitSetInfoList` to create a split set or a `feeSplitSetId` to reuse an existing one.

## Catalyst configuration

`CATALYST_ENABLED` defaults to `false` in Docker Compose and the application. In that mode, the portal skips the fee secret and leaves the Catalyst fee routes disabled.

The local Vault init script seeds `operation_portal/catalyst/settings` with the values below. To enable fees, set the base URLs for your deployment in `catalyst/settings` under the portal's Vault KV v2 mount (`ENGINE_PATH`, usually `operation_portal`). Set `CATALYST_ENABLED: true` in the portal service's `environment` section in `docker-compose.yml` and recreate the container. The entrypoint passes the value to Java as a system property.

```json
{
  "adminEndpoint": "http://catalyst-admin:8080/",
  "feeEndpoint": "http://catalyst-fee:8081/",
  "allowNonFutureEffectiveAt": false
}
```

Both endpoints are required when fees are enabled. Set `allowNonFutureEffectiveAt` to `true` to allow fee policy approvals with an `effectiveAt` at or before approval time. When it is `false` or omitted, `effectiveAt` must be strictly after approval time. Future times are allowed in either mode.

The contracts follow Catalyst `dev/kssll` commit `130e4aa`. Response DTOs ignore unknown JSON properties for forward compatibility.
