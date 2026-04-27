package com.livreur.di;

import com.livreur.data.local.AppDatabase;
import com.livreur.data.local.ReviewDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
    "cast",
    "deprecation"
})
public final class DatabaseModule_ProvideReviewDaoFactory implements Factory<ReviewDao> {
  private final Provider<AppDatabase> databaseProvider;

  public DatabaseModule_ProvideReviewDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ReviewDao get() {
    return provideReviewDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideReviewDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideReviewDaoFactory(databaseProvider);
  }

  public static ReviewDao provideReviewDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideReviewDao(database));
  }
}
