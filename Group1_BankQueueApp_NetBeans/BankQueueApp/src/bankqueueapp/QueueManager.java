package bankqueueapp;

import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

public class QueueManager {

    private LinkedList<Customer> priorityQueue;  
    private LinkedList<Customer> regularQueue;   
    private List<Customer> servedList;
    private List<Customer> nowServing;           

    private int numberOfTellers;
    private String[] tellerStatus; 

    public QueueManager(int numberOfTellers) {
        this.priorityQueue = new LinkedList<>();
        this.regularQueue = new LinkedList<>();
        this.servedList = new ArrayList<>();
        this.numberOfTellers = numberOfTellers;
        this.tellerStatus = new String[numberOfTellers];
        this.nowServing = new ArrayList<>();
        for (int i = 0; i < numberOfTellers; i++) {
            tellerStatus[i] = "Available";
            nowServing.add(null);
        }
    }

    public void enqueue(Customer c) {
        if (c.getPriority() == 1) {
            priorityQueue.add(c);
        } else {
            regularQueue.add(c);
        }
    }

    public Customer dequeue() {
        if (!priorityQueue.isEmpty()) return priorityQueue.poll();
        if (!regularQueue.isEmpty()) return regularQueue.poll();
        return null;
    }

    public Customer callNext(int tellerIndex) {
        Customer c = dequeue();
        if (c != null) {
            c.setServiceStartTime(java.time.LocalTime.now());
            nowServing.set(tellerIndex, c);
            tellerStatus[tellerIndex] = c.getTicketDisplay();
        }
        return c;
    }


    public Customer completeService(int tellerIndex) {
        Customer c = nowServing.get(tellerIndex);
        if (c != null) {
            c.setServiceEndTime(java.time.LocalTime.now());
            servedList.add(c);
            nowServing.set(tellerIndex, null);
            tellerStatus[tellerIndex] = "Available";
        }
        return c;
    }

    public void clearAll() {
        priorityQueue.clear();
        regularQueue.clear();
        servedList.clear();
        for (int i = 0; i < numberOfTellers; i++) {
            tellerStatus[i] = "Available";
            nowServing.set(i, null);
        }
        Customer.resetCounter();
    }

    public LinkedList<Customer> getPriorityQueue() { return priorityQueue; }
    public LinkedList<Customer> getRegularQueue() { return regularQueue; }
    public List<Customer> getServedList() { return servedList; }
    public String[] getTellerStatus() { return tellerStatus; }
    public Customer getNowServing(int i) { return nowServing.get(i); }
    public int getNumberOfTellers() { return numberOfTellers; }

    public int getTotalWaiting() {
        return priorityQueue.size() + regularQueue.size();
    }

    public double getAverageWaitTime() {
        if (servedList.isEmpty()) return 0;
        long total = 0;
        for (Customer c : servedList) total += c.getWaitingSeconds();
        return (double) total / servedList.size();
    }

    public double getAverageServiceTime() {
        if (servedList.isEmpty()) return 0;
        long total = 0;
        for (Customer c : servedList) total += c.getServiceSeconds();
        return (double) total / servedList.size();
    }
}
