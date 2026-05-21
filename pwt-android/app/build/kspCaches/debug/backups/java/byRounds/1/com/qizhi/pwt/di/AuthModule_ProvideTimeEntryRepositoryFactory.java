package com.qizhi.pwt.di;

import com.qizhi.pwt.data.remote.ApiService;
import com.qizhi.pwt.data.repository.TimeEntryRepository;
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
public final class AuthModule_ProvideTimeEntryRepositoryFactory implements Factory<TimeEntryRepository> {
  private final Provider<ApiService> apiServiceProvider;

  public AuthModule_ProvideTimeEntryRepositoryFactory(Provider<ApiService> apiServiceProvider) {
    this.apiServiceProvider = apiServiceProvider;
  }

  @Override
  public TimeEntryRepository get() {
    return provideTimeEntryRepository(apiServiceProvider.get());
  }

  public static AuthModule_ProvideTimeEntryRepositoryFactory create(
      Provider<ApiService> apiServiceProvider) {
    return new AuthModule_ProvideTimeEntryRepositoryFactory(apiServiceProvider);
  }

  public static TimeEntryRepository provideTimeEntryRepository(ApiService apiService) {
    return Preconditions.checkNotNullFromProvides(AuthModule.INSTANCE.provideTimeEntryRepository(apiService));
  }
}
