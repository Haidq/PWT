package com.qizhi.pwt.ui.projects;

import com.qizhi.pwt.data.repository.ProjectMemberRepository;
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
public final class ProjectDetailViewModel_Factory implements Factory<ProjectDetailViewModel> {
  private final Provider<ProjectMemberRepository> projectMemberRepositoryProvider;

  public ProjectDetailViewModel_Factory(
      Provider<ProjectMemberRepository> projectMemberRepositoryProvider) {
    this.projectMemberRepositoryProvider = projectMemberRepositoryProvider;
  }

  @Override
  public ProjectDetailViewModel get() {
    return newInstance(projectMemberRepositoryProvider.get());
  }

  public static ProjectDetailViewModel_Factory create(
      Provider<ProjectMemberRepository> projectMemberRepositoryProvider) {
    return new ProjectDetailViewModel_Factory(projectMemberRepositoryProvider);
  }

  public static ProjectDetailViewModel newInstance(
      ProjectMemberRepository projectMemberRepository) {
    return new ProjectDetailViewModel(projectMemberRepository);
  }
}
