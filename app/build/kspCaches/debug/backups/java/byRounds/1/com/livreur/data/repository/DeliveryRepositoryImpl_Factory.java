package com.livreur.data.repository;

import com.livreur.data.local.OrderDao;
import com.livreur.data.local.RestaurantDao;
import com.livreur.data.local.ReviewDao;
import com.livreur.data.local.UserDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DeliveryRepositoryImpl_Factory implements Factory<DeliveryRepositoryImpl> {
  private final Provider<UserDao> userDaoProvider;

  private final Provider<RestaurantDao> restaurantDaoProvider;

  private final Provider<OrderDao> orderDaoProvider;

  private final Provider<ReviewDao> reviewDaoProvider;

  public DeliveryRepositoryImpl_Factory(Provider<UserDao> userDaoProvider,
      Provider<RestaurantDao> restaurantDaoProvider, Provider<OrderDao> orderDaoProvider,
      Provider<ReviewDao> reviewDaoProvider) {
    this.userDaoProvider = userDaoProvider;
    this.restaurantDaoProvider = restaurantDaoProvider;
    this.orderDaoProvider = orderDaoProvider;
    this.reviewDaoProvider = reviewDaoProvider;
  }

  @Override
  public DeliveryRepositoryImpl get() {
    return newInstance(userDaoProvider.get(), restaurantDaoProvider.get(), orderDaoProvider.get(), reviewDaoProvider.get());
  }

  public static DeliveryRepositoryImpl_Factory create(Provider<UserDao> userDaoProvider,
      Provider<RestaurantDao> restaurantDaoProvider, Provider<OrderDao> orderDaoProvider,
      Provider<ReviewDao> reviewDaoProvider) {
    return new DeliveryRepositoryImpl_Factory(userDaoProvider, restaurantDaoProvider, orderDaoProvider, reviewDaoProvider);
  }

  public static DeliveryRepositoryImpl newInstance(UserDao userDao, RestaurantDao restaurantDao,
      OrderDao orderDao, ReviewDao reviewDao) {
    return new DeliveryRepositoryImpl(userDao, restaurantDao, orderDao, reviewDao);
  }
}
