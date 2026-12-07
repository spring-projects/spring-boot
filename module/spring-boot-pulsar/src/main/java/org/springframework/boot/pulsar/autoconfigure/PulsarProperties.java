/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.pulsar.autoconfigure;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.pulsar.client.api.AutoClusterFailoverBuilder.FailoverPolicy;
import org.apache.pulsar.client.api.CompressionType;
import org.apache.pulsar.client.api.HashingScheme;
import org.apache.pulsar.client.api.MessageRoutingMode;
import org.apache.pulsar.client.api.ProducerAccessMode;
import org.apache.pulsar.client.api.RegexSubscriptionMode;
import org.apache.pulsar.client.api.SubscriptionInitialPosition;
import org.apache.pulsar.client.api.SubscriptionMode;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.DeprecatedConfigurationProperty;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.util.Assert;

/**
 * Configuration properties Apache Pulsar.
 *
 * @author Chris Bono
 * @author Phillip Webb
 * @author Swamy Mavuri
 * @author Vedran Pavic
 * @since 4.0.0
 * @deprecated since 4.2.0 for removal in 4.4.0 in favor of
 * <a href="https://github.com/apache/pulsar-spring">pulsar-spring</a>
 */
@ConfigurationProperties("spring.pulsar")
@Deprecated(since = "4.2.0", forRemoval = true)
public class PulsarProperties {

	private final Client client = new Client();

	private final Admin admin = new Admin();

	private final Defaults defaults = new Defaults();

	private final Function function = new Function();

	private final Producer producer = new Producer();

	private final Consumer consumer = new Consumer();

	private final Listener listener = new Listener();

	private final Reader reader = new Reader();

	private final Template template = new Template();

	private final Transaction transaction = new Transaction();

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Client getClient() {
		return this.client;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Admin getAdmin() {
		return this.admin;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Defaults getDefaults() {
		return this.defaults;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Producer getProducer() {
		return this.producer;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Consumer getConsumer() {
		return this.consumer;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Listener getListener() {
		return this.listener;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Reader getReader() {
		return this.reader;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Function getFunction() {
		return this.function;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Template getTemplate() {
		return this.template;
	}

	@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
	public Transaction getTransaction() {
		return this.transaction;
	}

	public static class Client {

		/**
		 * Pulsar service URL in the format '(pulsar|pulsar+ssl)://host:port'.
		 */
		private String serviceUrl = "pulsar://localhost:6650";

		/**
		 * Client operation timeout.
		 */
		private Duration operationTimeout = Duration.ofSeconds(30);

		/**
		 * Client lookup timeout.
		 */
		private @Nullable Duration lookupTimeout;

		/**
		 * Duration to wait for a connection to a broker to be established.
		 */
		private Duration connectionTimeout = Duration.ofSeconds(10);

		/**
		 * Authentication settings.
		 */
		private final Authentication authentication = new Authentication();

		/**
		 * Thread related configuration.
		 */
		private final Threads threads = new Threads();

		/**
		 * Failover settings.
		 */
		private final Failover failover = new Failover();

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public String getServiceUrl() {
			return this.serviceUrl;
		}

		public void setServiceUrl(String serviceUrl) {
			this.serviceUrl = serviceUrl;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getOperationTimeout() {
			return this.operationTimeout;
		}

		public void setOperationTimeout(Duration operationTimeout) {
			this.operationTimeout = operationTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Duration getLookupTimeout() {
			return this.lookupTimeout;
		}

		public void setLookupTimeout(@Nullable Duration lookupTimeout) {
			this.lookupTimeout = lookupTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getConnectionTimeout() {
			return this.connectionTimeout;
		}

		public void setConnectionTimeout(Duration connectionTimeout) {
			this.connectionTimeout = connectionTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Authentication getAuthentication() {
			return this.authentication;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Threads getThreads() {
			return this.threads;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Failover getFailover() {
			return this.failover;
		}

	}

	public static class Admin {

		/**
		 * Pulsar web URL for the admin endpoint in the format '(http|https)://host:port'.
		 */
		private String serviceUrl = "http://localhost:8080";

		/**
		 * Duration to wait for a connection to server to be established.
		 */
		private Duration connectionTimeout = Duration.ofMinutes(1);

		/**
		 * Server response read time out for any request.
		 */
		private Duration readTimeout = Duration.ofMinutes(1);

		/**
		 * Server request time out for any request.
		 */
		private Duration requestTimeout = Duration.ofMinutes(5);

		/**
		 * Authentication settings.
		 */
		private final Authentication authentication = new Authentication();

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public String getServiceUrl() {
			return this.serviceUrl;
		}

		public void setServiceUrl(String serviceUrl) {
			this.serviceUrl = serviceUrl;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getConnectionTimeout() {
			return this.connectionTimeout;
		}

		public void setConnectionTimeout(Duration connectionTimeout) {
			this.connectionTimeout = connectionTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getReadTimeout() {
			return this.readTimeout;
		}

		public void setReadTimeout(Duration readTimeout) {
			this.readTimeout = readTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getRequestTimeout() {
			return this.requestTimeout;
		}

		public void setRequestTimeout(Duration requestTimeout) {
			this.requestTimeout = requestTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Authentication getAuthentication() {
			return this.authentication;
		}

	}

	public static class Defaults {

		/**
		 * List of mappings from message type to topic name and schema info to use as a
		 * defaults when a topic name and/or schema is not explicitly specified when
		 * producing or consuming messages of the mapped type.
		 */
		private List<TypeMapping> typeMappings = new ArrayList<>();

		private final Topic topic = new Topic();

		public List<TypeMapping> getTypeMappings() {
			return this.typeMappings;
		}

		public void setTypeMappings(List<TypeMapping> typeMappings) {
			this.typeMappings = typeMappings;
		}

		public Topic getTopic() {
			return this.topic;
		}

		/**
		 * A mapping from message type to topic and/or schema info to use (at least one of
		 * {@code topicName} or {@code schemaInfo} must be specified.
		 *
		 * @param messageType the message type
		 * @param topicName the topic name
		 * @param schemaInfo the schema info
		 */
		public record TypeMapping(Class<?> messageType, @Nullable String topicName, @Nullable SchemaInfo schemaInfo) {

			public TypeMapping {
				Assert.notNull(messageType, "'messageType' must not be null");
				Assert.isTrue(topicName != null || schemaInfo != null,
						"At least one of 'topicName' or 'schemaInfo' must not be null");
			}

		}

		/**
		 * Represents a schema - holds enough information to construct an actual schema
		 * instance.
		 *
		 * @param schemaType schema type
		 * @param messageKeyType message key type (required for key value type)
		 */
		public record SchemaInfo(SchemaType schemaType, @Nullable Class<?> messageKeyType) {

			public SchemaInfo {
				Assert.notNull(schemaType, "'schemaType' must not be null");
				Assert.isTrue(schemaType != SchemaType.NONE, "'schemaType' must not be NONE");
				Assert.isTrue(messageKeyType == null || schemaType == SchemaType.KEY_VALUE,
						"'messageKeyType' can only be set when 'schemaType' is KEY_VALUE");
			}

		}

		public static class Topic {

			/**
			 * Default tenant to use when producing or consuming messages against a
			 * non-fully-qualified topic URL.
			 */
			private String tenant = "public";

			/**
			 * Default namespace to use when producing or consuming messages against a
			 * non-fully-qualified topic URL.
			 */
			private String namespace = "default";

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public String getTenant() {
				return this.tenant;
			}

			public void setTenant(String tenant) {
				this.tenant = tenant;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public String getNamespace() {
				return this.namespace;
			}

			public void setNamespace(String namespace) {
				this.namespace = namespace;
			}

		}

	}

	public static class Function {

		/**
		 * Whether to stop processing further function creates/updates when a failure
		 * occurs.
		 */
		private boolean failFast = true;

		/**
		 * Whether to throw an exception if any failure is encountered during server
		 * startup while creating/updating functions.
		 */
		private boolean propagateFailures = true;

		/**
		 * Whether to throw an exception if any failure is encountered during server
		 * shutdown while enforcing stop policy on functions.
		 */
		private boolean propagateStopFailures;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isFailFast() {
			return this.failFast;
		}

		public void setFailFast(boolean failFast) {
			this.failFast = failFast;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isPropagateFailures() {
			return this.propagateFailures;
		}

		public void setPropagateFailures(boolean propagateFailures) {
			this.propagateFailures = propagateFailures;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isPropagateStopFailures() {
			return this.propagateStopFailures;
		}

		public void setPropagateStopFailures(boolean propagateStopFailures) {
			this.propagateStopFailures = propagateStopFailures;
		}

	}

	public static class Producer {

		/**
		 * Name for the producer. If not assigned, a unique name is generated.
		 */
		private @Nullable String name;

		/**
		 * Topic the producer will publish to.
		 */
		private @Nullable String topicName;

		/**
		 * Time before a message has to be acknowledged by the broker.
		 */
		private Duration sendTimeout = Duration.ofSeconds(30);

		/**
		 * Message routing mode for a partitioned producer.
		 */
		private MessageRoutingMode messageRoutingMode = MessageRoutingMode.RoundRobinPartition;

		/**
		 * Message hashing scheme to choose the partition to which the message is
		 * published.
		 */
		private HashingScheme hashingScheme = HashingScheme.JavaStringHash;

		/**
		 * Whether to automatically batch messages.
		 */
		private boolean batchingEnabled = true;

		/**
		 * Whether to split large-size messages into multiple chunks.
		 */
		private boolean chunkingEnabled;

		/**
		 * Message compression type.
		 */
		private @Nullable CompressionType compressionType;

		/**
		 * Type of access to the topic the producer requires.
		 */
		private ProducerAccessMode accessMode = ProducerAccessMode.Shared;

		private final Cache cache = new Cache();

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getName() {
			return this.name;
		}

		public void setName(@Nullable String name) {
			this.name = name;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getTopicName() {
			return this.topicName;
		}

		public void setTopicName(@Nullable String topicName) {
			this.topicName = topicName;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Duration getSendTimeout() {
			return this.sendTimeout;
		}

		public void setSendTimeout(Duration sendTimeout) {
			this.sendTimeout = sendTimeout;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public MessageRoutingMode getMessageRoutingMode() {
			return this.messageRoutingMode;
		}

		public void setMessageRoutingMode(MessageRoutingMode messageRoutingMode) {
			this.messageRoutingMode = messageRoutingMode;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public HashingScheme getHashingScheme() {
			return this.hashingScheme;
		}

		public void setHashingScheme(HashingScheme hashingScheme) {
			this.hashingScheme = hashingScheme;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isBatchingEnabled() {
			return this.batchingEnabled;
		}

		public void setBatchingEnabled(boolean batchingEnabled) {
			this.batchingEnabled = batchingEnabled;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isChunkingEnabled() {
			return this.chunkingEnabled;
		}

		public void setChunkingEnabled(boolean chunkingEnabled) {
			this.chunkingEnabled = chunkingEnabled;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable CompressionType getCompressionType() {
			return this.compressionType;
		}

		public void setCompressionType(@Nullable CompressionType compressionType) {
			this.compressionType = compressionType;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public ProducerAccessMode getAccessMode() {
			return this.accessMode;
		}

		public void setAccessMode(ProducerAccessMode accessMode) {
			this.accessMode = accessMode;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Cache getCache() {
			return this.cache;
		}

		public static class Cache {

			/**
			 * Time period to expire unused entries in the cache.
			 */
			private Duration expireAfterAccess = Duration.ofMinutes(1);

			/**
			 * Maximum size of cache (entries).
			 */
			private long maximumSize = 1000L;

			/**
			 * Initial size of cache.
			 */
			private int initialCapacity = 50;

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public Duration getExpireAfterAccess() {
				return this.expireAfterAccess;
			}

			public void setExpireAfterAccess(Duration expireAfterAccess) {
				this.expireAfterAccess = expireAfterAccess;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public long getMaximumSize() {
				return this.maximumSize;
			}

			public void setMaximumSize(long maximumSize) {
				this.maximumSize = maximumSize;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public int getInitialCapacity() {
				return this.initialCapacity;
			}

			public void setInitialCapacity(int initialCapacity) {
				this.initialCapacity = initialCapacity;
			}

		}

	}

	public static class Consumer {

		/**
		 * Consumer name to identify a particular consumer from the topic stats.
		 */
		private @Nullable String name;

		/**
		 * Topics the consumer subscribes to.
		 */
		private @Nullable List<String> topics;

		/**
		 * Pattern for topics the consumer subscribes to.
		 */
		private @Nullable Pattern topicsPattern;

		/**
		 * Priority level for shared subscription consumers.
		 */
		private int priorityLevel;

		/**
		 * Whether to read messages from the compacted topic rather than the full message
		 * backlog.
		 */
		private boolean readCompacted;

		/**
		 * Dead letter policy to use.
		 */
		@NestedConfigurationProperty
		private @Nullable DeadLetterPolicy deadLetterPolicy;

		/**
		 * Consumer subscription properties.
		 */
		private final Subscription subscription = new Subscription();

		/**
		 * Whether to auto retry messages.
		 */
		private boolean retryEnable;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getName() {
			return this.name;
		}

		public void setName(@Nullable String name) {
			this.name = name;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Consumer.Subscription getSubscription() {
			return this.subscription;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable List<String> getTopics() {
			return this.topics;
		}

		public void setTopics(@Nullable List<String> topics) {
			this.topics = topics;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Pattern getTopicsPattern() {
			return this.topicsPattern;
		}

		public void setTopicsPattern(@Nullable Pattern topicsPattern) {
			this.topicsPattern = topicsPattern;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public int getPriorityLevel() {
			return this.priorityLevel;
		}

		public void setPriorityLevel(int priorityLevel) {
			this.priorityLevel = priorityLevel;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isReadCompacted() {
			return this.readCompacted;
		}

		public void setReadCompacted(boolean readCompacted) {
			this.readCompacted = readCompacted;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable DeadLetterPolicy getDeadLetterPolicy() {
			return this.deadLetterPolicy;
		}

		public void setDeadLetterPolicy(@Nullable DeadLetterPolicy deadLetterPolicy) {
			this.deadLetterPolicy = deadLetterPolicy;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isRetryEnable() {
			return this.retryEnable;
		}

		public void setRetryEnable(boolean retryEnable) {
			this.retryEnable = retryEnable;
		}

		public static class Subscription {

			/**
			 * Subscription name for the consumer.
			 */
			private @Nullable String name;

			/**
			 * Position where to initialize a newly created subscription.
			 */
			private SubscriptionInitialPosition initialPosition = SubscriptionInitialPosition.Latest;

			/**
			 * Subscription mode to be used when subscribing to the topic.
			 */
			private SubscriptionMode mode = SubscriptionMode.Durable;

			/**
			 * Determines which type of topics (persistent, non-persistent, or all) the
			 * consumer should be subscribed to when using pattern subscriptions.
			 */
			private RegexSubscriptionMode topicsMode = RegexSubscriptionMode.PersistentOnly;

			/**
			 * Subscription type to be used when subscribing to a topic.
			 */
			private SubscriptionType type = SubscriptionType.Exclusive;

			public @Nullable String getName() {
				return this.name;
			}

			public void setName(@Nullable String name) {
				this.name = name;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public SubscriptionInitialPosition getInitialPosition() {
				return this.initialPosition;
			}

			public void setInitialPosition(SubscriptionInitialPosition initialPosition) {
				this.initialPosition = initialPosition;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public SubscriptionMode getMode() {
				return this.mode;
			}

			public void setMode(SubscriptionMode mode) {
				this.mode = mode;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public RegexSubscriptionMode getTopicsMode() {
				return this.topicsMode;
			}

			public void setTopicsMode(RegexSubscriptionMode topicsMode) {
				this.topicsMode = topicsMode;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public SubscriptionType getType() {
				return this.type;
			}

			public void setType(SubscriptionType type) {
				this.type = type;
			}

		}

		public static class DeadLetterPolicy {

			/**
			 * Maximum number of times that a message will be redelivered before being
			 * sent to the dead letter queue.
			 */
			private int maxRedeliverCount;

			/**
			 * Name of the retry topic where the failing messages will be sent.
			 */
			private @Nullable String retryLetterTopic;

			/**
			 * Name of the dead topic where the failing messages will be sent.
			 */
			private @Nullable String deadLetterTopic;

			/**
			 * Name of the initial subscription of the dead letter topic. When not set,
			 * the initial subscription will not be created. However, when the property is
			 * set then the broker's 'allowAutoSubscriptionCreation' must be enabled or
			 * the DLQ producer will fail.
			 */
			private @Nullable String initialSubscriptionName;

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public int getMaxRedeliverCount() {
				return this.maxRedeliverCount;
			}

			public void setMaxRedeliverCount(int maxRedeliverCount) {
				this.maxRedeliverCount = maxRedeliverCount;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public @Nullable String getRetryLetterTopic() {
				return this.retryLetterTopic;
			}

			public void setRetryLetterTopic(@Nullable String retryLetterTopic) {
				this.retryLetterTopic = retryLetterTopic;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public @Nullable String getDeadLetterTopic() {
				return this.deadLetterTopic;
			}

			public void setDeadLetterTopic(@Nullable String deadLetterTopic) {
				this.deadLetterTopic = deadLetterTopic;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public @Nullable String getInitialSubscriptionName() {
				return this.initialSubscriptionName;
			}

			public void setInitialSubscriptionName(@Nullable String initialSubscriptionName) {
				this.initialSubscriptionName = initialSubscriptionName;
			}

		}

	}

	public static class Listener {

		/**
		 * SchemaType of the consumed messages.
		 */
		private @Nullable SchemaType schemaType;

		/**
		 * Number of threads used by listener container.
		 */
		private @Nullable Integer concurrency;

		/**
		 * Whether to record observations for when the Observations API is available and
		 * the client supports it.
		 */
		private boolean observationEnabled;

		public @Nullable SchemaType getSchemaType() {
			return this.schemaType;
		}

		public void setSchemaType(@Nullable SchemaType schemaType) {
			this.schemaType = schemaType;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Integer getConcurrency() {
			return this.concurrency;
		}

		public void setConcurrency(@Nullable Integer concurrency) {
			this.concurrency = concurrency;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isObservationEnabled() {
			return this.observationEnabled;
		}

		public void setObservationEnabled(boolean observationEnabled) {
			this.observationEnabled = observationEnabled;
		}

	}

	public static class Reader {

		/**
		 * Reader name.
		 */
		private @Nullable String name;

		/**
		 * Topics the reader subscribes to.
		 */
		private @Nullable List<String> topics;

		/**
		 * Subscription name.
		 */
		private @Nullable String subscriptionName;

		/**
		 * Prefix of subscription role.
		 */
		private @Nullable String subscriptionRolePrefix;

		/**
		 * Whether to read messages from a compacted topic rather than a full message
		 * backlog of a topic.
		 */
		private boolean readCompacted;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getName() {
			return this.name;
		}

		public void setName(@Nullable String name) {
			this.name = name;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable List<String> getTopics() {
			return this.topics;
		}

		public void setTopics(@Nullable List<String> topics) {
			this.topics = topics;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getSubscriptionName() {
			return this.subscriptionName;
		}

		public void setSubscriptionName(@Nullable String subscriptionName) {
			this.subscriptionName = subscriptionName;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getSubscriptionRolePrefix() {
			return this.subscriptionRolePrefix;
		}

		public void setSubscriptionRolePrefix(@Nullable String subscriptionRolePrefix) {
			this.subscriptionRolePrefix = subscriptionRolePrefix;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isReadCompacted() {
			return this.readCompacted;
		}

		public void setReadCompacted(boolean readCompacted) {
			this.readCompacted = readCompacted;
		}

	}

	public static class Template {

		/**
		 * Whether to record observations for when the Observations API is available.
		 */
		private boolean observationsEnabled;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isObservationsEnabled() {
			return this.observationsEnabled;
		}

		public void setObservationsEnabled(boolean observationsEnabled) {
			this.observationsEnabled = observationsEnabled;
		}

	}

	public static class Transaction {

		/**
		 * Whether transaction support is enabled.
		 */
		private boolean enabled;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public boolean isEnabled() {
			return this.enabled;
		}

		public void setEnabled(boolean enabled) {
			this.enabled = enabled;
		}

	}

	public static class Authentication {

		/**
		 * Fully qualified class name of the authentication plugin.
		 */
		private @Nullable String pluginClassName;

		/**
		 * Authentication parameter(s) as a map of parameter names to parameter values.
		 */
		private Map<String, String> param = new LinkedHashMap<>();

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable String getPluginClassName() {
			return this.pluginClassName;
		}

		public void setPluginClassName(@Nullable String pluginClassName) {
			this.pluginClassName = pluginClassName;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public Map<String, String> getParam() {
			return this.param;
		}

		public void setParam(Map<String, String> param) {
			this.param = param;
		}

	}

	public static class Threads {

		/**
		 * Number of threads to be used for handling connections to brokers.
		 */
		private @Nullable Integer io;

		/**
		 * Number of threads to be used for message listeners.
		 */
		private @Nullable Integer listener;

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Integer getIo() {
			return this.io;
		}

		public void setIo(@Nullable Integer io) {
			this.io = io;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Integer getListener() {
			return this.listener;
		}

		public void setListener(@Nullable Integer listener) {
			this.listener = listener;
		}

	}

	public static class Failover {

		/**
		 * Cluster failover policy.
		 */
		private FailoverPolicy policy = FailoverPolicy.ORDER;

		/**
		 * Delay before the Pulsar client switches from the primary cluster to the backup
		 * cluster.
		 */
		private @Nullable Duration delay;

		/**
		 * Delay before the Pulsar client switches from the backup cluster to the primary
		 * cluster.
		 */
		private @Nullable Duration switchBackDelay;

		/**
		 * Frequency of performing a probe task.
		 */
		private @Nullable Duration checkInterval;

		/**
		 * List of backup clusters. The backup cluster is chosen in the sequence of the
		 * given list. If all backup clusters are available, the Pulsar client chooses the
		 * first backup cluster.
		 */
		private List<BackupCluster> backupClusters = new ArrayList<>();

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public FailoverPolicy getPolicy() {
			return this.policy;
		}

		public void setPolicy(FailoverPolicy policy) {
			this.policy = policy;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Duration getDelay() {
			return this.delay;
		}

		public void setDelay(@Nullable Duration delay) {
			this.delay = delay;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Duration getSwitchBackDelay() {
			return this.switchBackDelay;
		}

		public void setSwitchBackDelay(@Nullable Duration switchBackDelay) {
			this.switchBackDelay = switchBackDelay;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public @Nullable Duration getCheckInterval() {
			return this.checkInterval;
		}

		public void setCheckInterval(@Nullable Duration checkInterval) {
			this.checkInterval = checkInterval;
		}

		@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
		public List<BackupCluster> getBackupClusters() {
			return this.backupClusters;
		}

		public void setBackupClusters(List<BackupCluster> backupClusters) {
			this.backupClusters = backupClusters;
		}

		public static class BackupCluster {

			/**
			 * Pulsar service URL in the format '(pulsar|pulsar+ssl)://host:port'.
			 */
			private String serviceUrl = "pulsar://localhost:6650";

			/**
			 * Authentication settings.
			 */
			private final Authentication authentication = new Authentication();

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public String getServiceUrl() {
				return this.serviceUrl;
			}

			public void setServiceUrl(String serviceUrl) {
				this.serviceUrl = serviceUrl;
			}

			@DeprecatedConfigurationProperty(since = "4.2.", reason = "module deprecated in favor of pulsar-spring")
			public Authentication getAuthentication() {
				return this.authentication;
			}

		}

	}

}
