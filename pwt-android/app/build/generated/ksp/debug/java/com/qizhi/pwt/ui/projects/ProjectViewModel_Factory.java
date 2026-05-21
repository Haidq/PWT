package com.qizhi.pwt.ui.projects;

import com.qizhi.pwt.data.repository.AdminRepository;
import com.qizhi.pwt.data.repository.ProjectRepository;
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
public final class ProjectViewModel_Factory implements Factory<ProjectViewModel> {
  private final Provider<ProjectRepository> projectRepositoryProvider;

  private final Provider<AdminRepository> adminRepositoryProvider;

  public ProjectViewModel_Factory(Provider<ProjectRepository> projectRepositoryProvider,
      Provider<AdminRepository> adminRepositoryProvider) {
    this.projectRepositoryProvider = projectRepositoryProvider;
    this.adminRepositoryProvider = adminRepositoryProvider;
  }

  @Override
  public ProjectViewModel get() {
    return newInstance(projectRepositoryProvider.get(), adminRepositoryProvider.get());
  }

  public static ProjectViewModel_Factory create(
      Provider<ProjectRepository> projectRepositoryProvider,
      Provider<AdminRepository> adminRepositoryProvider) {
    return new ProjectViewModel_Factory(projectRepositoryProvider, adminRepositoryProvider);
  }

  public static ProjectViewModel newInstance(ProjectRepository projectRepository,
      AdminRepository adminRepository) {
    return new ProjectViewModel(projectRepository, adminRepository);
  }
}
