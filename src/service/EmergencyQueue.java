package service;

import java.util.LinkedList;
import java.util.Queue;
import model.EmergencyCase;

public class EmergencyQueue {

    private final Queue<EmergencyCase> cases = new LinkedList<>();

    private boolean running = true;
    private Thread consumerThread;

    // Start the Consumer Thread
    public synchronized void startConsumer() {

        if (consumerThread != null && consumerThread.isAlive()) {
            return;
        }

        consumerThread = new Thread(() -> {

            try {
                while (true) {

                    EmergencyCase emergencyCase = receiveCase();

                    if (emergencyCase == null) {
                        break;
                    }

                    System.out.println("\n[CONSUMER THREAD]");
                    System.out.println("Emergency case received!");
                    System.out.println("Case ID: " + emergencyCase.getCaseId());
                    System.out.println("Patient: " + emergencyCase.getPatientName());
                    System.out.println("Severity: " + emergencyCase.getSeverity());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Consumer thread interrupted.");
            }

        }, "Emergency-Consumer");

        consumerThread.start();
    }

    // Add emergency case to queue
    public synchronized void addCase(EmergencyCase emergencyCase) {

        if (!running) {
            throw new IllegalStateException("Emergency queue is closed.");
        }

        cases.add(emergencyCase);

        // Wake up waiting Consumer Thread
        notifyAll();
    }

    // Producer Thread
    public void submitCase(EmergencyCase emergencyCase) {

        Thread producer = new Thread(() -> {

            addCase(emergencyCase);

            System.out.println("\n[PRODUCER THREAD]");
            System.out.println("Emergency case added to queue!");
            System.out.println("Case ID: " + emergencyCase.getCaseId());

        }, "Emergency-Producer-" + emergencyCase.getCaseId());

        producer.start();

        try {
            producer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Producer thread interrupted.");
        }
    }

    // Consumer receives emergency case
    public synchronized EmergencyCase receiveCase()
            throws InterruptedException {

        while (cases.isEmpty() && running) {
            wait();
        }

        if (cases.isEmpty()) {
            return null;
        }

        return cases.remove();
    }

    // Stop Consumer Thread safely
    public void shutdown() {

        synchronized (this) {
            running = false;
            notifyAll();
        }

        if (consumerThread != null) {
            try {
                consumerThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}