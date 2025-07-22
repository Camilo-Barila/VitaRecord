package com.example.vitarecord

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Query




interface ApiService {
    @GET("/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>//declara las funciones que pueden llamar a la api

    @POST("/recuperar-password")
    fun recuperarPassword(@Body datos: Map<String, String>): Call<RespuestaRecuperacion>

    // Registrar un nuevo usuario (usando RegistroRequest)
    @POST("registrarse")
    fun registrarUsuario(@Body request: RegistroRequest): Call<RegistroResponse>


    //login
    @POST("login")
    fun loginUsuario(@Body request: LoginRequest): Call<LoginResponse>

    @PUT("/usuarios/{id}")
    fun modificarUsuario(@Path("id") usuarioId: String, @Body request: RegistroRequest): Call<RegistroResponse>

    @GET("/usuarios/{id}")
    fun obtenerUsuarioPorId(@Path("id") usuarioId: String): Call<Usuario>

    @POST("profesionales")
    fun registrarProfesional(@Body profesional: ProfesionalModel): Call<Void>
    @GET("/profesionales")
    fun obtenerProfesionales(): Call<List<ProfesionalModel>>


    @GET("api/especialidades")
    fun obtenerEspecialidades(): Call<List<Especialidad>>

    @GET("api/provincias")
    fun obtenerProvincias(): Call<List<ProvinciaModel>>

    @GET("api/horarios")
    fun obtenerHorarios(): Call<List<HorarioAtencion>>

    @GET("/profesionales/{id}")
    fun obtenerProfesionalPorId(@Path("id") id: String): Call<ProfesionalModel>

    @DELETE("profesionales/{id}")
    fun eliminarProfesional(@Path("id") id: String): Call<Void>

    @PUT("/profesionales/{id}")
    fun modificarProfesional(@Path("id") id: String, @Body profesional: ProfesionalModel): Call<Void>

    @GET("/api/tipo-turno")
    fun obtenerTiposTurno(): Call<List<TipoTurnoModel>>

    @POST("/api/turnos")
    fun guardarTurno(@Body turno: TurnoPostModel): Call<Void>

    @GET("/api/turnos")
    fun obtenerTurnos(@Query("usuarioId") usuarioId: String): Call<List<TurnoModel>>



    @DELETE("/api/turnos/{id}")
    fun eliminarTurno(@Path("id") id: String): Call<Void>

    @GET("/api/turnos/{id}")
    fun obtenerTurnoPorId(@Path("id") id: String): Call<TurnoModel>

    @PUT("/api/turnos/{id}")
    fun modificarTurno(@Path("id") id: String, @Body turno: TurnoPostModel): Call<Void>




}