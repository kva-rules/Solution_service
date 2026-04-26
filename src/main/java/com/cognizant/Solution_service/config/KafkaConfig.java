package com.cognizant.Solution_service.config;

import com.cognizant.Solution_service.kafka.SolutionEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${app.kafka.topics.solution-created}")
    private String solutionCreatedTopic;

    @Value("${app.kafka.topics.solution-updated}")
    private String solutionUpdatedTopic;

    @Value("${app.kafka.topics.solution-approved}")
    private String solutionApprovedTopic;

    @Value("${app.kafka.topics.solution-rejected}")
    private String solutionRejectedTopic;

    @Value("${app.kafka.topics.solution-commented}")
    private String solutionCommentedTopic;

    @Value("${app.kafka.topics.solution-voted}")
    private String solutionVotedTopic;

    @Bean
    public ProducerFactory<String, SolutionEvent> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, SolutionEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    public ProducerFactory<String, Object> genericProducerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, true);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, Object> genericKafkaTemplate() {
        return new KafkaTemplate<>(genericProducerFactory());
    }

    @Bean
    public NewTopic solutionCreatedTopic() {
        return TopicBuilder.name(solutionCreatedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic solutionUpdatedTopic() {
        return TopicBuilder.name(solutionUpdatedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic solutionApprovedTopic() {
        return TopicBuilder.name(solutionApprovedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic solutionRejectedTopic() {
        return TopicBuilder.name(solutionRejectedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic solutionCommentedTopic() {
        return TopicBuilder.name(solutionCommentedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic solutionVotedTopic() {
        return TopicBuilder.name(solutionVotedTopic).partitions(3).replicas(1).build();
    }
}
