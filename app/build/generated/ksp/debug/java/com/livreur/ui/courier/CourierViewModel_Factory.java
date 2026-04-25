package com.livreur.ui.courier;

import com.livreur.domain.repository.DeliveryRepository;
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
    "cast",
    "deprecation"
})
public final class CourierViewModel_Factory implements Factory<CourierViewModel> {
  private final Provider<DeliveryRepository> repositoryProvider;

  public CourierViewModel_Factory(Provider<DeliveryRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CourierViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static CourierViewModel_Factory create(Provider<DeliveryRepository> repositoryProvider) {
    return new CourierViewModel_Factory(repositoryProvider);
  }

  public static CourierViewModel newInstance(DeliveryRepository repository) {
    return new CourierViewModel(repository);
  }
}
