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
package com.thitsaworks.operation_portal.core.catalyst.services;

import com.thitsaworks.operation_portal.core.catalyst.api.fee.AddPolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateFeePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.fee.CreateAndScheduleFeePolicy;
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
import com.thitsaworks.operation_portal.core.catalyst.api.ratepair.GetRatepairSummaries;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetCurrentRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.CreateRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.AddRatePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.EnableRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.DisableRatePolicy;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.RemoveRatePolicySchedule;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicies;
import com.thitsaworks.operation_portal.core.catalyst.api.ratepolicy.GetRatePolicySchedules;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

import java.util.List;

public interface CatalystAdminService {

    @GET("/scenarios/{id}")
    Call<GetScenario.Response> getScenario(@Path("id") String scenarioId);

    @GET("/scenarios/currencies")
    Call<List<String>> getCurrencies();

    @GET("/rounding-types")
    Call<List<String>> getRoundingTypes();

    @GET("/scenarios")
    Call<GetScenarioList.Response> getScenarios(@Query("active") String active,
                                                @Query("page") Integer page,
                                                @Query("pageSize") Integer pageSize);

    @GET("/scenarios/get-current-fee-policy")
    Call<GetCurrentFeePolicy.Response> getCurrentFeePolicy(@Query("scenarioId") String scenarioId);

    @GET("/scenarios/get-schedules")
    Call<GetPolicyScheduleList.Response> getPolicySchedules(@Query("scenarioId") String scenarioId,
                                                            @Query("page") Integer page,
                                                            @Query("pageSize") Integer pageSize);

    @GET("/fee-policies")
    Call<List<GetFeePolicyList.Response>> getFeePolicies(@Query("currency") String currency);

    @GET("/fee-policies/{policyId}")
    Call<GetCurrentFeePolicy.Response> getFeePolicy(@Path("policyId") Long feePolicyId);

    @POST("/fee-splits/create")
    Call<CreateFeeSplitSet.Response> createFeeSplitSet(@Body CreateFeeSplitSet.Request request);

    @POST("/fee-policies/create")
    Call<CreateFeePolicy.Response> createFeePolicy(@Body CreateFeePolicy.Request request);

    @POST("/fee-policies/create-and-schedule")
    Call<CreateAndScheduleFeePolicy.Response> createAndScheduleFeePolicy(
        @Body CreateAndScheduleFeePolicy.Request request);

    @POST("/fee-policies/templatize")
    Call<TemplatizeFeePolicy.Response> templatizeFeePolicy(@Body TemplatizeFeePolicy.Request request);

    @POST("/scenarios/create")
    Call<CreateScenario.Response> createScenario(@Body CreateScenario.Request request);

    @POST("/scenarios/add-schedule")
    Call<AddPolicySchedule.Response> addPolicySchedule(@Body AddPolicySchedule.Request request);

    @POST("/scenarios/remove-schedule")
    Call<RemovePolicySchedule.Response> removePolicySchedule(@Body RemovePolicySchedule.Request request);

    @POST("/scenarios/disable")
    Call<DisableScenario.Response> disableScenario(@Body DisableScenario.Request request);

    @POST("/scenarios/enable")
    Call<EnableScenario.Response> enableScenario(@Body EnableScenario.Request request);

    @GET("/rate-policies/all-rate-pairs")
    Call<List<String>> getRatepairs();

    @GET("/rate-policies/rate-pairs")
    Call<GetRatepairSummaries.Response> getRatepairSummaries();

    @GET("/rate-policies/get-policies")
    Call<GetRatePolicies.Response> getRatePolicies(@Query("ratePair") String ratePair);

    @POST("/rate-policies/create")
    Call<CreateRatePolicy.Response> createRatePolicy(@Body CreateRatePolicy.Request request);

    @POST("/rate-policies/enable")
    Call<EnableRatePolicy.Response> enableRatePolicy(@Body EnableRatePolicy.Request request);

    @POST("/rate-policies/disable")
    Call<DisableRatePolicy.Response> disableRatePolicy(@Body DisableRatePolicy.Request request);

    @POST("/rate-policies/remove-schedule")
    Call<RemoveRatePolicySchedule.Response> removeRatePolicySchedule(
        @Body RemoveRatePolicySchedule.Request request);

    @GET("/rate-policies/get-current-policy")
    Call<GetCurrentRatePolicy.Response> getCurrentRatePolicy(@Query("ratePair") String ratePair);

    @POST("/rate-policy-schedules/add")
    Call<AddRatePolicySchedule.Response> addRatePolicySchedule(
        @Body AddRatePolicySchedule.Request request);

    @GET("/rate-policy-schedules")
    Call<GetRatePolicySchedules.Response> getRatePolicySchedules(
        @Query("ratePair") String ratePair);
}
