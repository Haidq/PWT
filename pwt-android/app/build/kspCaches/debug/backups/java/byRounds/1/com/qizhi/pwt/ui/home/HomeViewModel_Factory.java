package com.qizhi.pwt.ui.home;

import com.qizhi.pwt.data.repository.ProjectMemberRepository;
import com.qizhi.pwt.data.repository.TimeEntryRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ProjectMemberRepository> projectMemberRepositoryProvider;

  private final Provider<TimeEntryRepository> timeEntryRepositoryProvider;

  public HomeViewModel_Factory(Provider<ProjectMemberRepository> projectMemberRepositoryProvider,
      Provider<TimeEntryRepository> timeEntryRepositoryProvider) {
    this.projectMemberRepositoryProvider = projectMemberRepositoryProvider;
    this.timeEntryRepositoryProvider = timeEntryRepositoryProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(projectMemberRepositoryProvider.get(), timeEntryRepositoryProvider.get());
  }

  public static HomeViewModel_Factory create(
      Provider<ProjectMemberRepository> projectMemberRepositoryProvider,
      Provider<TimeEntryRepository> timeEntryRepositoryProvider) {
    return new HomeViewModel_Factory(projectMemberRepositoryProvider, timeEntryRepositoryProvider);
  }

  public static HomeViewModel newInstance(ProjectMemberRepository projectMemberRepository,
      TimeEntryRepository timeEntryRepository) {
    return new HomeViewModel(projectMemberRepository, timeEntryRepository);
  }
}
