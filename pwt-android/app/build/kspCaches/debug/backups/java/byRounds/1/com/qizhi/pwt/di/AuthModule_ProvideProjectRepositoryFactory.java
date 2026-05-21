package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.ApiService;
import com.qizhi.pwt.data.repository.ProjectRepository;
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
public final class AuthModule_ProvideProjectRepositoryFactory implements Factory<ProjectRepository> {
  private final Provider<ApiService> apiServiceProvider;

  public AuthModule_ProvideProjectRepositoryFactory(Provider<ApiService> apiServiceProvider) {
    this.apiServiceProvider = apiServiceProvider;
  }

  @Override
  public ProjectRepository get() {
    return provideProjectRepository(apiServiceProvider.get());
  }

  public static AuthModule_ProvideProjectRepositoryFactory create(
      Provider<ApiService> apiServiceProvider) {
    return new AuthModule_ProvideProjectRepositoryFactory(apiServiceProvider);
  }

  public static ProjectRepository provideProjectRepository(ApiService apiService) {
    return Preconditions.checkNotNullFromProvides(AuthModule.INSTANCE.provideProjectRepository(apiService));
  }
}
