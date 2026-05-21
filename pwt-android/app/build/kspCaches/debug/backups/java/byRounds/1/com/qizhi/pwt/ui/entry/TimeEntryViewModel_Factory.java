package com.qizhi.pwt.ui.entry;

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
public final class TimeEntryViewModel_Factory implements Factory<TimeEntryViewModel> {
  private final Provider<TimeEntryRepository> timeEntryRepositoryProvider;

  private final Provider<ProjectMemberRepository> projectMemberRepositoryProvider;

  public TimeEntryViewModel_Factory(Provider<TimeEntryRepository> timeEntryRepositoryProvider,
      Provider<ProjectMemberRepository> projectMemberRepositoryProvider) {
    this.timeEntryRepositoryProvider = timeEntryRepositoryProvider;
    this.projectMemberRepositoryProvider = projectMemberRepositoryProvider;
  }

  @Override
  public TimeEntryViewModel get() {
    return newInstance(timeEntryRepositoryProvider.get(), projectMemberRepositoryProvider.get());
  }

  public static TimeEntryViewModel_Factory create(
      Provider<TimeEntryRepository> timeEntryRepositoryProvider,
      Provider<ProjectMemberRepository> projectMemberRepositoryProvider) {
    return new TimeEntryViewModel_Factory(timeEntryRepositoryProvider, projectMemberRepositoryProvider);
  }

  public static TimeEntryViewModel newInstance(TimeEntryRepository timeEntryRepository,
      ProjectMemberRepository projectMemberRepository) {
    return new TimeEntryViewModel(timeEntryRepository, projectMemberRepository);
  }
}
