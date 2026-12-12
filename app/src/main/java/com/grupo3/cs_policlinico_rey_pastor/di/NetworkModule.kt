package com.grupo3.cs_policlinico_rey_pastor.di

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.grupo3.cs_policlinico_rey_pastor.data.local.SessionManager
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.AuthInterceptor
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.repository.AgendaRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.AuthRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.CatalogoRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.CitasRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.HorariosRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.NotificacionesRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.data.repository.PerfilRepositoryImpl
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AuthRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CatalogoRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.NotificacionesRepository
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.PerfilRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "https://7o2n94ndm0.execute-api.us-east-1.amazonaws.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val gson = GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideCitaSmartApi(retrofit: Retrofit): CitaSmartApi {
        return retrofit.create(CitaSmartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(api: CitaSmartApi, sessionManager: SessionManager): AuthRepository {
        return AuthRepositoryImpl(api, sessionManager)
    }

    @Provides
    @Singleton
    fun providePerfilRepository(api: CitaSmartApi): PerfilRepository {
        return PerfilRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideNotificacionesRepository(api: CitaSmartApi): NotificacionesRepository {
        return NotificacionesRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideCatalogoRepository(api: CitaSmartApi): CatalogoRepository {
        return CatalogoRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideCitasRepository(api: CitaSmartApi): CitasRepository {
        return CitasRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideAgendaRepository(api: CitaSmartApi): AgendaRepository {
        return AgendaRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideHorariosRepository(api: CitaSmartApi): HorariosRepository {
        return HorariosRepositoryImpl(api)
    }
}
