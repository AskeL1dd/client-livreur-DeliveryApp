package com.livreur.di;

import com.livreur.data.local.OrderDao;
import com.livreur.data.local.RestaurantDao;
import com.livreur.data.local.ReviewDao;
import com.livreur.data.local.UserDao;
import com.livreur.domain.repository.DeliveryRepository;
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
    "cast",
    "deprecation"
})
public final class DatabaseModule_ProvideRepositoryFactory implements Factory<DeliveryRepository> {
  private final Provider<UserDao> userDaoProvider;

  private final Provider<RestaurantDao> restaurantDaoProvider;

  private final Provider<OrderDao> orderDaoProvider;

  private final Provider<ReviewDao> reviewDaoProvider;

  public DatabaseModule_ProvideRepositoryFactory(Provider<UserDao> userDaoProvider,
      Provider<RestaurantDao> restaurantDaoProvider, Provider<OrderDao> orderDaoProvider,
      Provider<ReviewDao> reviewDaoProvider) {
    this.userDaoProvider = userDaoProvider;
    this.restaurantDaoProvider = restaurantDaoProvider;
    this.orderDaoProvider = orderDaoProvider;
    this.reviewDaoProvider = reviewDaoProvider;
  }

  @Override
  public DeliveryRepository get() {
    return provideRepository(userDaoProvider.get(), restaurantDaoProvider.get(), orderDaoProvider.get(), reviewDaoProvider.get());
  }

  public static DatabaseModule_ProvideRepositoryFactory create(Provider<UserDao> userDaoProvider,
      Provider<RestaurantDao> restaurantDaoProvider, Provider<OrderDao> orderDaoProvider,
      Provider<ReviewDao> reviewDaoProvider) {
    return new DatabaseModule_ProvideRepositoryFactory(userDaoProvider, restaurantDaoProvider, orderDaoProvider, reviewDaoProvider);
  }

  public static DeliveryRepository provideRepository(UserDao userDao, RestaurantDao restaurantDao,
      OrderDao orderDao, ReviewDao reviewDao) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideRepository(userDao, restaurantDao, orderDao, reviewDao));
  }
}
