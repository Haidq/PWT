package com.qizhi.pwt.di

import android.content.Context
import com.qizhi.pwt.data.repository.AdminRepository
import com.qizhi.pwt.data.repository.ApprovalRepository
import com.qizhi.pwt.data.repository.DashboardRepository
import com.qizhi.pwt.data.repository.ExportRepository
import com.qizhi.pwt.data.repository.HolidayRepository
import com.qizhi.pwt.data.repository.AuthRepository
import com.qizhi.pwt.data.repository.ProjectMemberRepository
import com.qizhi.pwt.data.repository.ProjectRepository
import com.qizhi.pwt.data.repository.TimeEntryRepository
import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.util.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager {
        return TokenManager(context)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(apiService: ApiService, tokenManager: TokenManager): AuthRepository {
        return AuthRepository(apiService, tokenManager)
    }

    @Provides
    @Singleton
    fun provideAdminRepository(apiService: ApiService): AdminRepository {
        return AdminRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideProjectRepository(apiService: ApiService): ProjectRepository {
        return ProjectRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideProjectMemberRepository(apiService: ApiService): ProjectMemberRepository {
        return ProjectMemberRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideTimeEntryRepository(apiService: ApiService): TimeEntryRepository {
        return TimeEntryRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideApprovalRepository(apiService: ApiService): ApprovalRepository {
        return ApprovalRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideDashboardRepository(apiService: ApiService): DashboardRepository {
        return DashboardRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideExportRepository(apiService: ApiService, @ApplicationContext context: Context): ExportRepository {
        return ExportRepository(apiService, context)
    }

    @Provides
    @Singleton
    fun provideHolidayRepository(apiService: ApiService): HolidayRepository {
        return HolidayRepository(apiService)
    }
}
