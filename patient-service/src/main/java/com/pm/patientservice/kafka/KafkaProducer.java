package com.pm.patientservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.pm.patientservice.model.Patient;

import patient.events.PatientEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class KafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(Patient patient) {
        PatientEvent event = PatientEvent.newBuilder()
                .setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_CREATED")
                .build();
        try {
            log.info("Sent patient event to Kafka:");
            kafkaTemplate.send("patient", event.toByteArray());
            log.info("[PatientId: {}, Name: {}, Email: {}, Type: {}]",
                    event.getPatientId(),
                    event.getName(),
                    event.getEmail(),
                    event.getEventType());
        } catch (Exception e) {
            log.error("Failed to send patient event to Kafka", e);
        }
    }
}
