package com.example.myapplication;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/admin/employees")
    Call<Void> addEmployeeAccount(@Body AddEmployeeRequest request);

    @GET("api/stock")
    Call<List<Item>> getItems();

    @POST("api/stock")
    Call<Void> addItem(@Body Item item);

    @DELETE("api/stock/{id}")
    Call<Void> deleteItem(@Path("id") int stockId);

    @GET("api/admin/requests")
    Call<List<ItemRequest1>> getAllEmployeeRequests();

    @PATCH("api/admin/requests/{id}/status")
    Call<ItemRequest1> updateRequestStatus(
            @Path("id") int requestId,
            @Body StatusUpdateRequest body
    );

    @DELETE("api/admin/requests/{id}")
    Call<Void> deleteRequest(@Path("id") int requestId);

    @DELETE("api/admin/requests/approved")
    Call<Void> clearApprovedRequests();

    @DELETE("api/admin/requests/processed")
    Call<Void> clearProcessedAdminRequests();

    @DELETE("api/employee/requests/all")
    Call<Void> clearEmployeeRequests();

    @DELETE("api/employee/requests/processed")
    Call<Void> clearProcessedEmployeeRequests(@Query("employee_id") int employeeId);

    @GET("api/employee/my-requests")
    Call<List<ItemRequest1>> getMyRequests();

    @POST("api/reports")
    Call<ReportModel> submitReport(@Body ReportModel report);

    @GET("api/reports")
    Call<List<ReportModel>> getReports();
}
