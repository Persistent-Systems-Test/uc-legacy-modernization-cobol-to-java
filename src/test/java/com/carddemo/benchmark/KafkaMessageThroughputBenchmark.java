package com.carddemo.benchmark;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * JMH benchmarks for Kafka message throughput — validates that the Java-based
 * messaging infrastructure meets or exceeds MQ/IMS throughput targets.
 *
 * Benchmarks the Kafka equivalents of:
 *   MQ PUT  (Authorization request)  → Kafka producer send
 *   MQ GET  (Authorization reply)    → Kafka consumer poll
 *   IMS LOG (Fraud event)            → Kafka producer send (high volume)
 *
 * Throughput targets:
 *   Producer: >= 5000 messages/second
 *   Consumer: >= 5000 messages/second
 *   End-to-end (produce + consume): >= 2000 messages/second
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Fork(value = 1, jvmArgs = {"-Xms512m", "-Xmx1024m"})
@Warmup(iterations = 2, time = 5)
@Measurement(iterations = 3, time = 10)
public class KafkaMessageThroughputBenchmark {

    private KafkaContainer kafka;
    private KafkaProducer<String, String> producer;
    private KafkaConsumer<String, String> consumer;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BENCH_TOPIC = "carddemo.bench.events";
    private int messageCounter = 0;

    @Setup(Level.Trial)
    public void setUp() throws ExecutionException, InterruptedException {
        kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));
        kafka.start();

        // Create topic
        Properties adminProps = new Properties();
        adminProps.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        try (AdminClient admin = AdminClient.create(adminProps)) {
            admin.createTopics(List.of(
                    new NewTopic(BENCH_TOPIC, 3, (short) 1)
            )).all().get();
        }

        // Create producer
        Properties prodProps = new Properties();
        prodProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        prodProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        prodProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        prodProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        prodProps.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        producer = new KafkaProducer<>(prodProps);

        // Create consumer
        Properties consProps = new Properties();
        consProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consProps.put(ConsumerConfig.GROUP_ID_CONFIG, "bench-" + UUID.randomUUID());
        consProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        consumer = new KafkaConsumer<>(consProps);
        consumer.subscribe(Collections.singletonList(BENCH_TOPIC));
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (producer != null) producer.close();
        if (consumer != null) consumer.close();
        if (kafka != null) kafka.stop();
    }

    /**
     * Benchmarks Kafka producer throughput (MQ PUT equivalent).
     * Simulates authorization request or fraud event publishing.
     */
    @Benchmark
    public void producerThroughput() throws Exception {
        ObjectNode message = objectMapper.createObjectNode();
        message.put("eventType", "AUTH_REQUEST");
        message.put("cardNumber", "0500024453765740");
        message.put("amount", 150.00);
        message.put("sequence", messageCounter++);
        message.put("timestamp", System.currentTimeMillis());

        producer.send(new ProducerRecord<>(BENCH_TOPIC,
                message.get("cardNumber").asText(),
                objectMapper.writeValueAsString(message)));
    }

    /**
     * Benchmarks Kafka consumer throughput (MQ GET equivalent).
     * Simulates reading authorization replies or fraud events.
     */
    @Benchmark
    public int consumerThroughput() {
        ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
        return records.count();
    }

    /**
     * Benchmarks end-to-end produce + flush (synchronous MQ PUT equivalent).
     * This measures the worst-case latency for a single message round-trip.
     */
    @Benchmark
    public void synchronousProduceSend() throws Exception {
        ObjectNode message = objectMapper.createObjectNode();
        message.put("eventType", "FRAUD_ALERT");
        message.put("cardNumber", "0683586198171516");
        message.put("riskScore", 95);
        message.put("timestamp", System.currentTimeMillis());

        producer.send(new ProducerRecord<>(BENCH_TOPIC,
                message.get("cardNumber").asText(),
                objectMapper.writeValueAsString(message))).get(); // blocking send
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(KafkaMessageThroughputBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}
