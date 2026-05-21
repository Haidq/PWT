package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.ApiService;
import com.qizhi.pwt.data.repository.AdminRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class AuthModule_ProvideAdminRepositoryFactory implements Factory<AdminRepository> {
  private final Provider<ApiService> apiServiceProvider;

  public AuthModule_ProvideAdminRepositoryFactory(Provider<ApiService> apiServiceProvider) {
    this.apiServiceProvider = apiServiceProvider;
  }

  @Override
  public AdminRepository get() {
    return provideAdminRepository(apiServiceProvider.get());
  }

  public static AuthModule_ProvideAdminRepositoryFactory create(
      Provider<ApiService> apiServiceProvider) {
    return new AuthModule_ProvideAdminRepositoryFactory(apiServiceProvider);
  }

  public static AdminRepository provideAdminRepository(ApiService apiService) {
    return Preconditions.checkNotNullFromProvides(AuthModule.INSTANCE.provideAdminRepository(apiService));
  }
}
