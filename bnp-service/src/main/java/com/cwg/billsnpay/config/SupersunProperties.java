package com.cwg.billsnpay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 17, 2016  7:55 PM
 * -------------------------------------------------------------
 */
@ConfigurationProperties(prefix = "supersun", ignoreUnknownFields = false)
@Data
public class SupersunProperties {

	private final Async async = new Async();


	private final Cache cache = new Cache();


	private final Metrics metrics = new Metrics();

	@Data
	public static class Async {

		private int corePoolSize;// = 2;

		private int maxPoolSize;// = 50;

		private int queueCapacity;// = 10000;
	}

	@Data
	public static class Cache {

		private final Ehcache ehcache = new Ehcache();
		private final Hazelcast hazelcast = new Hazelcast();
		private int timeToLiveSeconds = 3600;

		@Data
		public static class Ehcache {

			private String maxBytesLocalHeap = "16M";
		}

		@Data
		public static class Hazelcast {

			private int backupCount = 1;
		}
	}

	@Data
	public static class Metrics {

		private final Jmx jmx = new Jmx();

		private final Spark spark = new Spark();

		private final Graphite graphite = new Graphite();

		private final Logs logs = new Logs();

		@Data
		public static class Jmx {

			private boolean enabled = true;
		}

		@Data
		public static class Spark {

			private boolean enabled = false;

			private String host = "localhost";

			private int port = 9999;
		}

		@Data
		public static class Graphite {

			private boolean enabled = false;

			private String host = "localhost";

			private int port = 2003;

			private String prefix = "BnpBeta";
		}

		@Data
		public static class Logs {

			private boolean enabled = false;

			private long reportFrequency = 60;
		}
	}

}
