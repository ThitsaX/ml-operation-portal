# Catalyst API integration

The operation portal proxies Catalyst Admin and Catalyst Fee APIs through authenticated endpoints.

## Postman collections

- [Catalyst GET APIs](vault/CatalystGetApis.postman_collection.json) includes the five read endpoints, query parameters, and example responses.
- [Catalyst Fee Approvals](vault/CatalystFeeApprovals.postman_collection.json) includes all ten request and process endpoints, with example request and response JSON.

Import both JSON files into Postman. Set `baseUrl` to the Operation Portal API URL without a trailing slash. Set `requesterAccessKey` and `requesterSecretKey` in your local Postman environment. For approval decisions, also set `approverAccessKey` and `approverSecretKey` for a separate authorized user. The collections use these values to sign requests.

For the GET collection, set `scenarioId` for current policy and schedule lookups. Optional filters and pagination parameters can be enabled in **Params**.

For the approval collection, send a request before its matching process call. Postman saves the returned `approvalRequestId` as a string. Set `approvalAction` to `APPROVED` or `REJECTED` before sending the process call.

## Direct portal endpoints

| Operation portal endpoint | Catalyst service | Upstream endpoint |
| --- | --- | --- |
| `GET /secured/catalyst/getFeeScenarioList?active={active}&page={page}&pageSize={pageSize}` | Admin | `GET /scenarios` |
| `GET /secured/catalyst/getCurrentFeePolicy?scenarioId={scenarioId}` | Admin | `GET /scenarios/get-current-fee-policy` |
| `GET /secured/catalyst/getFeePolicyScheduleList?scenarioId={scenarioId}&page={page}&pageSize={pageSize}` | Admin | `GET /scenarios/get-schedules` |
| `GET /secured/catalyst/getFeePolicyList?currency={currency}` | Admin | `GET /fee-policies` |
| `POST /secured/catalyst/templatizeFeePolicy` | Admin | `POST /fee-policies/templatize` |
| `POST /secured/catalyst/calculateFee` | Fee | `POST /fees/calculate` |

In the GET routes, `active`, `currency`, `page`, and `pageSize` are optional. `scenarioId` is required for the current policy and schedule list.

## Approval endpoints

`GET /secured/catalyst/getFeeApprovalList` lists visible fee approvals across all statuses, newest first. It requires the `GetFeeApprovalList` permission and accepts no query parameters. Users with any fee approval process permission see the full fee approval list. Other users see only their own requests.

The response uses the `pendingApprovalList` envelope from `GetPendingApprovalList`. Each row has a string `approvalRequestId`, epoch-second timestamps, and flat `scenario`, `currency`, `policyTarget`, and `applicationStatus` fields. Schedule removal uses the schedule ID as its target. The list reads scenario names and currencies from the saved approvals. Missing values are returned as `"unknown"`.

Each route in the table uses `POST` and the prefix `/secured/catalyst/`. A request creates a pending approval. Processing an approval with `APPROVED` triggers the corresponding Catalyst operation.

All five request routes require nonblank `scenarioName` and `currency` fields. The portal saves both and returns them as `scenario` and `currency` in the approval list. For scenario creation, Catalyst uses `scenarioName` as the name of the new scenario. For fee policy creation, `policyInfo.transactionCurrency` remains the transaction currency of the policy.

| Operation | Request route | Process route |
| --- | --- | --- |
| Scenario creation | `requestScenarioCreationApproval` | `processScenarioCreationApproval` |
| Scenario activation | `requestScenarioActivationApproval` | `processScenarioActivationApproval` |
| Scenario deactivation | `requestScenarioDeactivationApproval` | `processScenarioDeactivationApproval` |
| Fee policy creation and scheduling | `requestFeePolicyCreationApproval` | `processFeePolicyCreationApproval` |
| Fee policy schedule removal | `requestFeePolicyScheduleRemovalApproval` | `processFeePolicyScheduleRemovalApproval` |

## Catalyst configuration

When using Catalyst, set `CATALYST_ADMIN_ENDPOINT` and `CATALYST_FEE_ENDPOINT` to their respective base URLs. The Docker entrypoint passes both values to the application as Java system properties.

When either property is unset or blank, the portal uses `http://catalyst-admin.invalid/` or `http://catalyst-fee.invalid/` for that service. These placeholder URLs let the portal start without Catalyst. Calls to a service using a placeholder fail until a real endpoint is configured.

The contracts follow Catalyst `dev/kssll` commit `130e4aa`. Response DTOs ignore unknown JSON properties for forward compatibility.
