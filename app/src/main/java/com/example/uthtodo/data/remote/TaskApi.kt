package com.example.uthtodo.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Mock API của thầy: https://share.tryapps.store/mock/teach/tasks
 * Header: Authorization: Bearer <MOCK_API_TOKEN>
 */
interface TaskApi {
    /** Trang chủ, Danh sách: tải mọi việc khi mở màn hình. */
    @GET("mock/teach/tasks")
    suspend fun getTasks(): List<TaskDto>

    /** Chi tiết: mở khi bấm một việc. */
    @GET("mock/teach/tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): TaskDto

    /** Thêm mới. */
    @POST("mock/teach/tasks")
    suspend fun createTask(@Body task: TaskDto): Response<ResponseBody>

    /** Sửa / tick hoàn thành / thêm-xóa việc nhỏ. */
    @PATCH("mock/teach/tasks/{id}")
    suspend fun updateTask(@Path("id") id: Int, @Body task: TaskDto): Response<ResponseBody>

    /** Xóa công việc. */
    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<ResponseBody>
}
