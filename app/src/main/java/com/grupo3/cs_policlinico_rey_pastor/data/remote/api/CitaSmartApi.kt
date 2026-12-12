package com.grupo3.cs_policlinico_rey_pastor.data.remote.api

import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ActualizarCitaRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ActualizarPerfilRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.AgendaDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ApiResponseDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.AtencionResultadoDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.BloqueoDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CitaDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CitasDataDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearBloqueoRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearCitaRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearTurnoRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.DisponibilidadDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.EliminadoDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.EspecialidadesDataDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.FichaDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.HorariosDataDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.LoginRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.MarcadasDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.MarcarNotificacionRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.MedicosDataDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.NotificacionesDataDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.PerfilDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RecuperarDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RecuperarRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RegistrarAtencionRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RegistroRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.SesionDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.TurnoDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CitaSmartApi {
    @POST("auth/registro")
    suspend fun registrar(@Body body: RegistroRequestDto): ApiResponseDto<SesionDto>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): ApiResponseDto<SesionDto>

    @POST("auth/recuperar")
    suspend fun recuperar(@Body body: RecuperarRequestDto): ApiResponseDto<RecuperarDto>

    @GET("perfil")
    suspend fun getPerfil(): ApiResponseDto<PerfilDto>

    @PUT("perfil")
    suspend fun actualizarPerfil(@Body body: ActualizarPerfilRequestDto): ApiResponseDto<PerfilDto>

    @GET("notificaciones")
    suspend fun getNotificaciones(): ApiResponseDto<NotificacionesDataDto>

    @PUT("notificaciones")
    suspend fun marcarNotificaciones(@Body body: MarcarNotificacionRequestDto): ApiResponseDto<MarcadasDto>

    @GET("especialidades")
    suspend fun getEspecialidades(@Query("modalidad") modalidad: String?): ApiResponseDto<EspecialidadesDataDto>

    @GET("medicos")
    suspend fun getMedicos(
        @Query("especialidadId") especialidadId: String?,
        @Query("modalidad") modalidad: String?,
        @Query("q") busqueda: String?
    ): ApiResponseDto<MedicosDataDto>

    @GET("medicos/{id}/disponibilidad")
    suspend fun getDisponibilidad(
        @Path("id") medicoId: String,
        @Query("modalidad") modalidad: String,
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?
    ): ApiResponseDto<DisponibilidadDto>

    @POST("citas")
    suspend fun crearCita(@Body body: CrearCitaRequestDto): ApiResponseDto<CitaDto>

    @GET("citas")
    suspend fun getCitas(
        @Query("tipo") tipo: String,
        @Query("especialidadId") especialidadId: String?,
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?
    ): ApiResponseDto<CitasDataDto>

    @PUT("citas/{id}")
    suspend fun actualizarCita(@Path("id") citaId: String, @Body body: ActualizarCitaRequestDto): ApiResponseDto<CitaDto>

    @GET("agenda")
    suspend fun getAgenda(@Query("fecha") fecha: String?, @Query("vista") vista: String): ApiResponseDto<AgendaDto>

    @GET("pacientes/{id}/ficha")
    suspend fun getFicha(@Path("id") pacienteId: String, @Query("citaId") citaId: String): ApiResponseDto<FichaDto>

    @POST("citas/{id}/atencion")
    suspend fun registrarAtencion(@Path("id") citaId: String, @Body body: RegistrarAtencionRequestDto): ApiResponseDto<AtencionResultadoDto>

    @GET("horarios")
    suspend fun getHorarios(): ApiResponseDto<HorariosDataDto>

    @POST("horarios")
    suspend fun crearTurno(@Body body: CrearTurnoRequestDto): ApiResponseDto<TurnoDto>

    @POST("horarios")
    suspend fun crearBloqueo(@Body body: CrearBloqueoRequestDto): ApiResponseDto<BloqueoDto>

    @DELETE("horarios/{id}")
    suspend fun eliminarTurno(@Path("id") turnoId: String): ApiResponseDto<EliminadoDto>
}
