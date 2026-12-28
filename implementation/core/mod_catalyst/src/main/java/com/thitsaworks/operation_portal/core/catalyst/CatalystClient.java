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

package com.thitsaworks.operation_portal.core.catalyst;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thitsaworks.operation_portal.component.misc.exception.ErrorMessage;
import com.thitsaworks.operation_portal.component.misc.retrofit.RetrofitRunner;
import com.thitsaworks.operation_portal.component.misc.retrofit.RetrofitServiceBuilder;
import com.thitsaworks.operation_portal.component.misc.retrofit.converter.NullOrEmptyConverterFactory;
import com.thitsaworks.operation_portal.core.catalyst.api.currency.GetCurrencies;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.AddPolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CalculateFee;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateAndScheduleFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateFeeSplitSet;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.DisableScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.EnableScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetCurrentFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetFeePolicyList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetPolicyScheduleList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenarioList;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.GetScenario;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.RemovePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.TemplatizeFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepair.GetRatepairs;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepair.GetRatepairSummaries;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetCurrentRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.CreateRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.AddRatePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.EnableRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.DisableRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.RemoveRatePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicies;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import com.thitsaworks.operation_portal.core.catalyst.api.rounding.GetRoundingTypes;
import com.thitsaworks.operation_portal.core.catalyst.error.CatalystErrorDecoder;
import com.thitsaworks.operation_portal.core.catalyst.error.CatalystErrorResponse;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystErrors;
import com.thitsaworks.operation_portal.core.catalyst.exception.CatalystException;
import com.thitsaworks.operation_portal.core.catalyst.services.CatalystAdminService;
import com.thitsaworks.operation_portal.core.catalyst.services.CatalystFeeService;
import okhttp3.logging.HttpLoggingInterceptor;
import org.springframework.stereotype.Component;
import retrofit2.converter.jackson.JacksonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

import java.net.ConnectException;
import java.util.List;

@Component
public class CatalystClient {

    private final CatalystAdminService adminService;

    private final CatalystFeeService feeService;

    private final CatalystErrorDecoder errorDecoder;

    public CatalystClient(CatalystConfiguration.Settings settings) {

        if (!settings.enabled()) {
            this.adminService = null;
            this.feeService = null;
            this.errorDecoder = null;
            return;
        }

        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);

        this.adminService = this.buildService(
            CatalystAdminService.class, settings.adminEndpoint(), objectMapper);
        this.feeService = this.buildService(
            CatalystFeeService.class, settings.feeEndpoint(), objectMapper);
        this.errorDecoder = new CatalystErrorDecoder(objectMapper);
    }

    public GetScenarioList.Response getScenarios(GetScenarioList.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getScenarios(
                value.active(), value.page(), value.pageSize()));
    }

    public List<String> getCurrencies(GetCurrencies.Request request) throws CatalystException {

        return this.invoke(this.adminService, request, (service, value) -> service.getCurrencies());
    }

    public List<String> getRoundingTypes(GetRoundingTypes.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request, (service, value) -> service.getRoundingTypes());
    }

    public GetCurrentFeePolicy.Response getCurrentFeePolicy(GetCurrentFeePolicy.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getCurrentFeePolicy(value.scenarioId()));
    }

    public GetPolicyScheduleList.Response getPolicySchedules(GetPolicyScheduleList.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getPolicySchedules(
                value.scenarioId(), value.page(), value.pageSize()));
    }

    public List<GetFeePolicyList.Response> getFeePolicies(GetFeePolicyList.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getFeePolicies(value.currency()));
    }

    public CreateFeeSplitSet.Response createFeeSplitSet(CreateFeeSplitSet.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::createFeeSplitSet);
    }

    public CreateFeePolicy.Response createFeePolicy(CreateFeePolicy.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::createFeePolicy);
    }

    public CreateAndScheduleFeePolicy.Response createAndScheduleFeePolicy(CreateAndScheduleFeePolicy.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request, CatalystAdminService::createAndScheduleFeePolicy);
    }

    public TemplatizeFeePolicy.Response templatizeFeePolicy(TemplatizeFeePolicy.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::templatizeFeePolicy);
    }

    public CreateScenario.Response createScenario(CreateScenario.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::createScenario);
    }

    public AddPolicySchedule.Response addPolicySchedule(AddPolicySchedule.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::addPolicySchedule);
    }

    public RemovePolicySchedule.Response removePolicySchedule(RemovePolicySchedule.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::removePolicySchedule);
    }

    public DisableScenario.Response disableScenario(DisableScenario.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::disableScenario);
    }

    public EnableScenario.Response enableScenario(EnableScenario.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::enableScenario);
    }

    public CalculateFee.Response calculateFee(CalculateFee.Request request)
        throws CatalystException {

        return this.invoke(this.feeService, request, CatalystFeeService::calculateFee);
    }

    public CalculateFee.Response calculateFeeWithPolicy(CalculateFee.WithPolicyRequest request)
        throws CatalystException {

        return this.invoke(this.feeService, request, CatalystFeeService::calculateFeeWithPolicy);
    }

    public GetCurrentFeePolicy.Response getFeePolicy(Long feePolicyId) throws CatalystException {

        return this.invoke(this.adminService, feePolicyId, CatalystAdminService::getFeePolicy);
    }

    public List<String> getRatepairs(GetRatepairs.Request request) throws CatalystException {

        return this.invoke(this.adminService, request, (service, value) -> service.getRatepairs());
    }

    public GetRatepairSummaries.Response getRatepairSummaries(
        GetRatepairSummaries.Request request) throws CatalystException {

        return this.invoke(
            this.adminService, request, (service, value) -> service.getRatepairSummaries());
    }

    public GetRatePolicies.Response getRatePolicies(GetRatePolicies.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getRatePolicies(value.ratePair()));
    }

    public GetCurrentRatePolicy.Response getCurrentRatePolicy(GetCurrentRatePolicy.Request request)
        throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getCurrentRatePolicy(value.ratePair()));
    }

    public GetRatePolicySchedules.Response getRatePolicySchedules(
        GetRatePolicySchedules.Request request) throws CatalystException {

        return this.invoke(
            this.adminService, request,
            (service, value) -> service.getRatePolicySchedules(value.ratePair()));
    }

    public CreateRatePolicy.Response createRatePolicy(CreateRatePolicy.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::createRatePolicy);
    }

    public EnableRatePolicy.Response enableRatePolicy(EnableRatePolicy.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::enableRatePolicy);
    }

    public DisableRatePolicy.Response disableRatePolicy(DisableRatePolicy.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::disableRatePolicy);
    }

    public AddRatePolicySchedule.Response addRatePolicySchedule(AddRatePolicySchedule.Request request)
        throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::addRatePolicySchedule);
    }

    public RemoveRatePolicySchedule.Response removeRatePolicySchedule(
        RemoveRatePolicySchedule.Request request) throws CatalystException {

        return this.invoke(this.adminService, request, CatalystAdminService::removeRatePolicySchedule);
    }

    public GetScenario.Response getScenario(GetScenario.Request request) throws CatalystException {

        return this.invoke(this.adminService, request,
                           (service, value) -> service.getScenario(value.scenarioId()));
    }

    private <SERVICE> SERVICE buildService(Class<SERVICE> serviceType,
                                           String endpoint,
                                           ObjectMapper objectMapper) {

        return new RetrofitServiceBuilder<>(serviceType, endpoint)
                   .withHttpLogging(HttpLoggingInterceptor.Level.BODY, true)
                   .withConverterFactories(
                       new NullOrEmptyConverterFactory(), ScalarsConverterFactory.create(),
                       JacksonConverterFactory.create(objectMapper))
                   .withTimeouts(120, 120, 120)
                   .build();
    }

    private <SERVICE, REQUEST, RESPONSE> RESPONSE invoke(SERVICE service,
                                                         REQUEST request,
                                                         RetrofitRunner.Invocation<SERVICE, REQUEST, RESPONSE> invocation)
        throws CatalystException {

        if (service == null) {
            throw new CatalystException(CatalystErrors.FEE_DISABLED);
        }

        try {
            return RetrofitRunner.invoke(service, request, invocation, this.errorDecoder).body();
        } catch (RetrofitRunner.InvocationException e) {
            if (e.getErrorResponse() instanceof CatalystErrorResponse error) {
                throw new CatalystException(new ErrorMessage(error.errorCode(), error.message()));
            }
            if (e.getCause() instanceof ConnectException) {
                throw new CatalystException(CatalystErrors.CONNECTION_ERROR);
            }
            String description = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
            throw new CatalystException(CatalystErrors.API_ERROR.description(description));
        }
    }

}
