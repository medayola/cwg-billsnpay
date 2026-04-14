//package com.cwg.billsnpay.config;
//
//import com.cwg.billsnpay.domain.xtras.AppConstant;
//import com.zaxxer.hikari.HikariDataSource;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.orm.jpa.EntityScan;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
//import org.springframework.orm.jpa.JpaTransactionManager;
//import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
//import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
//import org.springframework.transaction.PlatformTransactionManager;
//import org.springframework.transaction.annotation.EnableTransactionManagement;
//
//import java.io.PrintWriter;
//import java.util.Properties;
//
///**
// * author   : Clement Nosariemen Ojo
// * email    : clement.ojo@.com, clement.ojo@cwlgroup.com
// * date     : May 09, 2016  4:49 PM
// */
//@Configuration
//@EnableJpaRepositories(basePackages = {AppConstant.BASE_PACKAGE})
//@EntityScan(basePackages = AppConstant.BASE_PACKAGE)
//@EnableTransactionManagement
//public class PersistenceConfig {
//
//	@Value("${spring.datasource.username}")
//	private String user;
//
//	@Value("${spring.datasource.password}")
//	private String password;
//
//	@Value("${spring.datasource.url}")
//	private String dataSourceUrl;
//
//	@Value("${spring.datasource.driverClassName}")
//	private String driverClassName;
//
//	@Value("${spring.datasource.poolName}")
//	private String poolName;
//
//	@Value("${spring.datasource.connectionTimeout}")
//	private int connectionTimeout;
//
//	@Value("${spring.datasource.maxLifetime}")
//	private int maxLifetime;
//
//	@Value("${spring.datasource.maximumPoolSize}")
//	private int maximumPoolSize;
//
//	@Value("${spring.datasource.minimumIdle}")
//	private int minimumIdle;
//
//	@Value("${spring.datasource.idleTimeout}")
//	private int idleTimeout;
//
//	@Bean
//	public HikariDataSource primaryDataSource() {
//		final HikariDataSource ds = new HikariDataSource();
////		ds.setMaximumPoolSize(20);
//		ds.setDriverClassName(driverClassName);
//		ds.setJdbcUrl(dataSourceUrl);
//
//		ds.setUsername(user);
//		ds.setPassword(password);
//		ds.addDataSourceProperty("logWriter",
//				new PrintWriter(System.out) + " \n************ kolpl ******\n\n");
//
//		// ds.addDataSourceProperty("dataSourceClassName", dataSourceClassName);
//
//		ds.addDataSourceProperty("cachePrepStmts", true);
//		ds.addDataSourceProperty("prepStmtCacheSize", 250);
//		ds.addDataSourceProperty("prepStmtCacheSqlLimit", 2048);
//		ds.addDataSourceProperty("useServerPrepStmts", true);
//
//		ds.addDataSourceProperty("poolName", poolName);
//		ds.addDataSourceProperty("maximumPoolSize", maximumPoolSize);
//		ds.addDataSourceProperty("maxLifetime", maxLifetime);
//		ds.addDataSourceProperty("minimumIdle", minimumIdle);
//		ds.addDataSourceProperty("connectionTimeout", connectionTimeout);
//		ds.addDataSourceProperty("idleTimeout", idleTimeout);
//
//		return ds;
//	}
//
//	@Bean(name = "transactionManager")
//	@Primary
//	public PlatformTransactionManager transactionManager() {
//		final JpaTransactionManager transactionManager = new JpaTransactionManager();
//		transactionManager.setDataSource(primaryDataSource());
//		transactionManager.setEntityManagerFactory(entityManagerFactory().getObject());
//		return transactionManager;
//	}
//
//	@Bean
//	public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
//		final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
//		em.setDataSource(primaryDataSource());
//		em.setPackagesToScan(AppConstant.BASE_PACKAGES_ARRAY);
//		em.setPersistenceUnitName("P_NAME");
//		final HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
//		// vendorAdapter.set
//		em.setJpaVendorAdapter(vendorAdapter);
//		em.setJpaProperties(additionalProperties());
//
//		return em;
//	}
//
//	private Properties additionalProperties() {
//		final Properties hibernateProperties = new Properties();
//		hibernateProperties.setProperty("hibernate.cache.use_second_level_cache", "false");
//		hibernateProperties.setProperty("hibernate.cache.use_query_cache", "true");
//
//		hibernateProperties.setProperty("hibernate.cache.region.factory_class",
//				"org.hibernate.cache.ehcache.SingletonEhCacheRegionFactory");
//
//		hibernateProperties.setProperty("hibernate.cache.use_minimal_puts", "true");
//		hibernateProperties.setProperty("hibernate.cache.hazelcast.use_lite_member", "true");
//
//
//		return hibernateProperties;
//	}
//}