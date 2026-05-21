package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.ApiService;
import com.qizhi.pwt.data.repository.AuthRepository;
import com.qizhi.pwt.util.TokenManager;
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
public final class AuthModule_ProvideAuthRepositoryFactory implements Factory<AuthRepository> {
  private final Provider<ApiService> apiServiceProvider;

  private final Provider<TokenManager> tokenManagerProvider;

  public AuthModule_ProvideAuthRepositoryFactory(Provider<ApiService> apiServiceProvider,
      Provider<TokenManager> tokenManagerProvider) {
    this.apiServiceProvider = apiServiceProvider;
    this.tokenManagerProvider = tokenManagerProvider;
  }

  @Override
  public AuthRepository get() {
    return provideAuthRepository(apiServiceProvider.get(), tokenManagerProvider.get());
  }

  public static AuthModule_ProvideAuthRepositoryFactory create(
      Provider<ApiService> apiServiceProvider, Provider<TokenManager> tokenManagerProvider) {
    return new AuthModule_ProvideAuthRepositoryFactory(apiServiceProvider, tokenManagerProvider);
  }

  public static AuthRepository provideAuthRepository(ApiService apiService,
      TokenManager tokenManager) {
    return Preconditions.checkNotNullFromProvides(AuthModule.INSTANCE.provideAuthRepository(apiService, tokenManager));
  }
}
