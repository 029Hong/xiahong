package com.example.wordmemorizer.network

import com.example.wordmemorizer.model.Word
import retrofit2.Response
import retrofit2.http.*

/**
 * 后端API接口定义
 * 定义所有与远程服务器交互的RESTful API
 */
interface ApiService {

    /** 获取所有单词 */
    @GET("api/words")
    suspend fun getWords(): Response<List<Word>>

    /** 根据ID获取单词 */
    @GET("api/words/{id}")
    suspend fun getWordById(@Path("id") id: Long): Response<Word>

    /** 添加单词 */
    @POST("api/words")
    suspend fun addWord(@Body word: Word): Response<Word>

    /** 更新单词 */
    @PUT("api/words/{id}")
    suspend fun updateWord(@Path("id") id: Long, @Body word: Word): Response<Word>

    /** 删除单词 */
    @DELETE("api/words/{id}")
    suspend fun deleteWord(@Path("id") id: Long): Response<Unit>

    /** 搜索单词 */
    @GET("api/words/search")
    suspend fun searchWords(@Query("q") query: String): Response<List<Word>>

    /** 同步本地数据到服务器 */
    @POST("api/words/sync")
    suspend fun syncWords(@Body words: List<Word>): Response<List<Word>>
}
