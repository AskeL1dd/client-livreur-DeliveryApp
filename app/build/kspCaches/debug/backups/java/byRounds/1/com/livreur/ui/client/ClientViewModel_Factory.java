package com.livreur.ui.client;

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
public final class ClientViewModel_Factory implements Factory<ClientViewModel> {
  private final Provider<DeliveryRepository> repositoryProvider;

  public ClientViewModel_Factory(Provider<DeliveryRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ClientViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ClientViewModel_Factory create(Provider<DeliveryRepository> repositoryProvider) {
    return new ClientViewModel_Factory(repositoryProvider);
  }

  public static ClientViewModel newInstance(DeliveryRepository repository) {
    return new ClientViewModel(repository);
  }
}
