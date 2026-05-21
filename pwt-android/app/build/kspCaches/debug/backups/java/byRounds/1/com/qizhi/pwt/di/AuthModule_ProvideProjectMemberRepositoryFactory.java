package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.ApiService;
import com.qizhi.pwt.data.repository.ProjectMemberRepository;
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
public final class AuthModule_ProvideProjectMemberRepositoryFactory implements Factory<ProjectMemberRepository> {
  private final Provider<ApiService> apiServiceProvider;

  public AuthModule_ProvideProjectMemberRepositoryFactory(Provider<ApiService> apiServiceProvider) {
    this.apiServiceProvider = apiServiceProvider;
  }

  @Override
  public ProjectMemberRepository get() {
    return provideProjectMemberRepository(apiServiceProvider.get());
  }

  public static AuthModule_ProvideProjectMemberRepositoryFactory create(
      Provider<ApiService> apiServiceProvider) {
    return new AuthModule_ProvideProjectMemberRepositoryFactory(apiServiceProvider);
  }

  public static ProjectMemberRepository provideProjectMemberRepository(ApiService apiService) {
    return Preconditions.checkNotNullFromProvides(AuthModule.INSTANCE.provideProjectMemberRepository(apiService));
  }
}
