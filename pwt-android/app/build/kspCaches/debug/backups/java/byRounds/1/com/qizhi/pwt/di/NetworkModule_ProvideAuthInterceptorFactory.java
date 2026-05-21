package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.AuthInterceptor;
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
public final class NetworkModule_ProvideAuthInterceptorFactory implements Factory<AuthInterceptor> {
  private final Provider<AuthInterceptor> authInterceptorProvider;

  public NetworkModule_ProvideAuthInterceptorFactory(
      Provider<AuthInterceptor> authInterceptorProvider) {
    this.authInterceptorProvider = authInterceptorProvider;
  }

  @Override
  public AuthInterceptor get() {
    return provideAuthInterceptor(authInterceptorProvider.get());
  }

  public static NetworkModule_ProvideAuthInterceptorFactory create(
      Provider<AuthInterceptor> authInterceptorProvider) {
    return new NetworkModule_ProvideAuthInterceptorFactory(authInterceptorProvider);
  }

  public static AuthInterceptor provideAuthInterceptor(AuthInterceptor authInterceptor) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideAuthInterceptor(authInterceptor));
  }
}
